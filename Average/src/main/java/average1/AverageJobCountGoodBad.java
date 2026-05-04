package average1;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.conf.Configured;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.DoubleWritable;
import org.apache.hadoop.io.LongWritable;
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

public class AverageJobCountGoodBad extends Configured implements Tool {

	public enum Counters {MAP, COMBINE, REDUCE}

	public static class AverageMapper extends Mapper<LongWritable, Text, Text, Text> {
		public Text outputKey = new Text();
		public Text outputValue = new Text();
		private boolean sawBad = false;
		private boolean sawGood = false;

		@Override
		protected void map(LongWritable key, Text value, Context context)
				throws IOException, InterruptedException {

			String line = value.toString();
			String[] words = line.split(",");

			if (words.length > 0) {
				String label = words[words.length - 1].trim();

				if (label.equalsIgnoreCase("Good")) {
					sawGood = true;
					outputKey.set("Good");
					outputValue.set("0,1"); // format: sum,count
					context.write(outputKey, outputValue);
				} else if (label.equalsIgnoreCase("Bad")) {
					sawBad = true;
					outputKey.set("Bad");
					outputValue.set("0,1");
					context.write(outputKey, outputValue);
				}
			}
		}

		@Override
		protected void cleanup(Context context) throws IOException, InterruptedException {
			// If the entire dataset had no "Bad" entries, emit one with a count of 0
			if (!sawBad) {
				outputKey.set("Bad");
				outputValue.set("0,0"); // 0 sum, 0 count
				context.write(outputKey, outputValue);
			}
			// Optional: do the same for Good if you want to be safe
			if (!sawGood) {
				outputKey.set("Good");
				outputValue.set("0,0");
				context.write(outputKey, outputValue);
			}
		}


	}

	public static class AverageCombiner extends Reducer<Text, Text, Text, Text> {
		private Text outputValue = new Text();
		private String COMMA = ",";
		
		@Override
		protected void reduce(Text key, Iterable<Text> values, Context context)
				throws IOException, InterruptedException {
			//long sum = 0;
			int count = 0;
			while(values.iterator().hasNext()) {
				String current = values.iterator().next().toString();
				String [] words = StringUtils.split(current,'\\', ',');
				//sum += Long.parseLong(words[0]);
				count += Integer.parseInt(words[1]);
			}
			outputValue.set(count + COMMA + count);
			context.write(key, outputValue);
			System.out.println("Inside Combiner");
			context.getCounter(Counters.COMBINE).increment(1);
		}		

		@Override
		protected void cleanup(Context context)
				throws IOException, InterruptedException {
			System.out.println("COMBINE counter = " + context.getCounter(Counters.COMBINE).getValue());
		}
	}

	public static class AverageReducer extends Reducer<Text, Text, Text, DoubleWritable> {
		DoubleWritable outputValue = new DoubleWritable();
		
		@Override
		protected void reduce(Text key, Iterable<Text> values, Context context)
				throws IOException, InterruptedException {
			//long sum = 0;
			int count = 0;
			while(values.iterator().hasNext()) {
				String current = values.iterator().next().toString();
				String [] words = StringUtils.split(current,'\\',',');
				//sum += Long.parseLong(words[0]);
				count += Integer.parseInt(words[1]);
			}
			//outputValue.set(((double) sum)/count);
			outputValue.set(count);
			context.write(key, outputValue);
			context.getCounter(Counters.REDUCE).increment(1);
			System.out.println("Inside Reducer");
		}

		@Override
		protected void cleanup(Context context)
				throws IOException, InterruptedException {
			System.out.println("REDUCE counter = " + context.getCounter(Counters.REDUCE).getValue());
		}
	}


	public int run(String[] arg0) throws Exception {
		Configuration conf = super.getConf();
		Job job = Job.getInstance(conf, "AverageJobCountGoodBad");
		job.setJarByClass(AverageJobCountGoodBad.class);

		Path out = new Path("average/goodbadcount");
		out.getFileSystem(conf).delete(out, true);
		FileInputFormat.setInputPaths(job, "average/goodbadappend/part-r-00000");
		FileOutputFormat.setOutputPath(job, out);
		

		job.setMapperClass(AverageMapper.class);
		job.setReducerClass(AverageReducer.class);
		job.setCombinerClass(AverageCombiner.class);
		job.setInputFormatClass(TextInputFormat.class);
		job.setOutputFormatClass(TextOutputFormat.class);
		job.setMapOutputKeyClass(Text.class);
		job.setMapOutputValueClass(Text.class);
		job.setOutputKeyClass(Text.class);
		job.setOutputValueClass(DoubleWritable.class);


		return job.waitForCompletion(true)?0:1;

	}


	public static void main(String[] args) {
		int result = 0;
		try {
			result = ToolRunner.run(new Configuration(),  new AverageJobCountGoodBad(), args);
		} catch (Exception e) {
			e.printStackTrace();
		}
		System.exit(result);

	}


}
