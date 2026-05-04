package average1;

//import average.AverageJob;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.conf.Configured;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.DoubleWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.input.TextInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.mapreduce.lib.output.TextOutputFormat;
import org.apache.hadoop.util.StringUtils;
import org.apache.hadoop.util.Tool;
import org.apache.hadoop.util.ToolRunner;


import java.io.IOException;

public class AverageJobGoodBad extends Configured implements Tool {
    public enum Counters {MAP, COMBINE, REDUCE, GOOD, BAD}

    public static class AverageMapper extends Mapper<LongWritable, Text, NullWritable, Text> {
        public Text outputValue = new Text();


        protected void map(LongWritable key, Text value, Context context)
                throws IOException, InterruptedException {
            StringBuilder sb = new StringBuilder();
            NullWritable outputKey = NullWritable.get();
            sb.append(value);
            String[] words = StringUtils.split(value.toString(), '\\', ',');
            if (words.length == 12 && isNumerical(words[9])) {
                sb.append(",Good");
                context.getCounter(Counters.GOOD).increment(1);
            } else {
                sb.append(",Bad");
                context.getCounter(Counters.BAD).increment(1);
            }

            outputValue.set(sb.toString());
            context.write(outputKey, outputValue);
        }

        private boolean isNumerical(String str) {
            if (str == null || str.isEmpty()) {
                return false;
            }
            try {
                Integer.parseInt(str);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }


        @Override
        protected void cleanup(Mapper.Context context)
                throws IOException, InterruptedException {
            System.out.println("MAP counter = " + context.getCounter(Counters.MAP).getValue());

        }

    }


    public int run(String[] arg0) throws Exception {
        Configuration conf = super.getConf();
        Job job = Job.getInstance(conf, "AverageJob");
        job.setJarByClass(AverageJobGoodBad.class);

        Path out = new Path("average/goodbadappend");
        out.getFileSystem(conf).delete(out, true);
        FileInputFormat.setInputPaths(job, "counties");
        FileOutputFormat.setOutputPath(job, out);


        job.setMapperClass(AverageMapper.class);
        job.setInputFormatClass(TextInputFormat.class);
        job.setOutputFormatClass(TextOutputFormat.class);
        job.setOutputKeyClass(NullWritable.class);
        job.setOutputValueClass(Text.class);


        return job.waitForCompletion(true) ? 0 : 1;

    }


    public static void main(String[] args) {
        int result = 0;
        try {
            result = ToolRunner.run(new Configuration(), new AverageJobGoodBad(), args);
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.exit(result);

    }
}

//
//	public static class AverageMapper extends Mapper<LongWritable, Text, NullWritable, Text> {
//		public Text outputValue = new Text();
//		public final String ONE = ",1";
//
//
//		@Override
//		protected void map(LongWritable key, Text value, Context context)
//				throws IOException, InterruptedException {
//			String [] words = StringUtils.split(value.toString(),'\\', ',');
//			if(words.length==12 && isNumerical(words[9])){
//				outputValue.set("Good"+ONE);
//			}
//			outputKey.set(words[1].trim());
//			outputValue.set(words[9] + ONE);
//			context.write(outputKey, outputValue);
//			context.getCounter(Counters.MAP).increment(1);
//
//
//			StringBuilder sb=new StringBuilder();
//			NullWritable outputKey = NullWritable.get();
//			sb.append(value);
//			String [] words = StringUtils.split(value.toString(),'\\', ',');
//			if(words.length==12 && isNumerical(words[9])){
//				sb.append(",Good");
//			}
//			else{
//				sb.append(",Bad");
//			}
//			outputValue.set(sb.toString());
//			context.write(outputKey, outputValue);
//		}
//
//		private boolean isNumerical(String word) {
//		}
//
//		@Override
//		protected void cleanup(Context context)
//				throws IOException, InterruptedException {
//			System.out.println("MAP counter = " + context.getCounter(Counters.MAP).getValue());
//
//		}
//
//
//	}
//
//	public static class AverageCombiner extends Reducer<Text, Text, Text, Text> {
//		private Text outputValue = new Text();
//		private String COMMA = ",";
//
//		@Override
//		protected void reduce(Text key, Iterable<Text> values, Context context)
//				throws IOException, InterruptedException {
//			long sum = 0;
//			int count = 0;
//			while(values.iterator().hasNext()) {
//				String current = values.iterator().next().toString();
//				String [] words = StringUtils.split(current,'\\', ',');
//				sum += Long.parseLong(words[0]);
//				count += Integer.parseInt(words[1]);
//			}
//			outputValue.set(sum + COMMA + count);
//			context.write(key, outputValue);
//			context.getCounter(Counters.COMBINE).increment(1);
//		}
//
//		@Override
//		protected void cleanup(Context context)
//				throws IOException, InterruptedException {
//			System.out.println("COMBINE counter = " + context.getCounter(Counters.COMBINE).getValue());
//		}
//	}
//
//	public static class AverageReducer extends Reducer<Text, Text, Text, DoubleWritable> {
//		DoubleWritable outputValue = new DoubleWritable();
//
//		@Override
//		protected void reduce(Text key, Iterable<Text> values, Context context)
//				throws IOException, InterruptedException {
//			long sum = 0;
//			int count = 0;
//			while(values.iterator().hasNext()) {
//				String current = values.iterator().next().toString();
//				String [] words = StringUtils.split(current,'\\',',');
//				sum += Long.parseLong(words[0]);
//				count += Integer.parseInt(words[1]);
//			}
//			outputValue.set(((double) sum)/count);
//			context.write(key, outputValue);
//			context.getCounter(Counters.REDUCE).increment(1);
//		}
//
//		@Override
//		protected void cleanup(Context context)
//				throws IOException, InterruptedException {
//			System.out.println("REDUCE counter = " + context.getCounter(Counters.REDUCE).getValue());
//		}
//	}
//
//
//	public int run(String[] arg0) throws Exception {
//		Configuration conf = super.getConf();
//		Job job = Job.getInstance(conf, "AverageJob");
//		job.setJarByClass(AverageJobGoodBad.class);
//
//		Path out = new Path("average");
//		out.getFileSystem(conf).delete(out, true);
//		FileInputFormat.setInputPaths(job, "counties");
//		FileOutputFormat.setOutputPath(job, out);
//
//
//		job.setMapperClass(AverageMapper.class);
//		job.setReducerClass(AverageReducer.class);
//		job.setCombinerClass(AverageCombiner.class);
//		job.setInputFormatClass(TextInputFormat.class);
//		job.setOutputFormatClass(TextOutputFormat.class);
//		job.setOutputKeyClass(Text.class);
//		job.setOutputValueClass(Text.class);
//
//
//		return job.waitForCompletion(true)?0:1;
//
//	}
//
//
//	public static void main(String[] args) {
//		int result = 0;
//		try {
//			result = ToolRunner.run(new Configuration(),  new AverageJobGoodBad(), args);
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		System.exit(result);
//
//	}
	//public class AverageJob extends Configured implements Tool {
//
//
//	public static class AverageMapper extends Mapper<LongWritable, Text, NullWritable, Text> {
//		public Text outputValue = new Text();
//
//
//		protected void map(LongWritable key, Text value, Context context)
//				throws IOException, InterruptedException {
//			StringBuilder sb=new StringBuilder();
//			NullWritable outputKey = NullWritable.get();
//			sb.append(value);
//			String [] words = StringUtils.split(value.toString(),'\\', ',');
//			if(words[1].trim().toUpperCase().charAt(0)>='A' && words[1].trim().toUpperCase().charAt(0)<='M'){
//				sb.append(",Northern");
//			}
//			else if(words[1].trim().toUpperCase().charAt(0)>='N' && words[1].trim().toUpperCase().charAt(0)<='Z'){
//				sb.append(",Southern");
//			}
//			else{
//				sb.append("Not a State");			}
//
//			outputValue.set(sb.toString());
//			context.write(outputKey, outputValue);
//		}
//
//		@Override
//		protected void cleanup(Context context)
//				throws IOException, InterruptedException {
////			System.out.println("MAP counter = " + context.getCounter(Counters.MAP).getValue());
//
//		}
//
//
//	}
//
//
//
//
//	public int run(String[] arg0) throws Exception {
//		Configuration conf = super.getConf();
//		Job job = Job.getInstance(conf, "AverageJob");
//		job.setJarByClass(AverageJob.class);
//
//		Path out = new Path("average1");
//		out.getFileSystem(conf).delete(out, true);
//		FileInputFormat.setInputPaths(job, "counties");
//		FileOutputFormat.setOutputPath(job, out);
//
//
//		job.setMapperClass(AverageMapper.class);
//		job.setInputFormatClass(TextInputFormat.class);
//		job.setOutputFormatClass(TextOutputFormat.class);
//		job.setOutputKeyClass(NullWritable.class);
//		job.setOutputValueClass(Text.class);
//
//
//		return job.waitForCompletion(true)?0:1;
//
//	}

