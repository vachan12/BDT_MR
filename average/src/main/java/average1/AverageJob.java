package average1;

import java.io.IOException;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.conf.Configured;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.NullWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.input.TextInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.mapreduce.lib.output.TextOutputFormat;
import org.apache.hadoop.util.StringUtils;
import org.apache.hadoop.util.Tool;
import org.apache.hadoop.util.ToolRunner;

public class AverageJob extends Configured implements Tool {


	public static class AverageMapper extends Mapper<LongWritable, Text, NullWritable, Text> {
		public Text outputValue = new Text();


		protected void map(LongWritable key, Text value, Context context)
				throws IOException, InterruptedException {
			StringBuilder sb=new StringBuilder();
			NullWritable outputKey = NullWritable.get();
			sb.append(value);
			String [] words = StringUtils.split(value.toString(),'\\', ',');
			if(words[1].trim().toUpperCase().charAt(0)>='A' && words[1].trim().toUpperCase().charAt(0)<='M'){
				sb.append(",Northern");
			}
			else if(words[1].trim().toUpperCase().charAt(0)>='N' && words[1].trim().toUpperCase().charAt(0)<='Z'){
				sb.append(",Southern");
			}
			else{
				sb.append("Not a State");			}

			outputValue.set(sb.toString());
			context.write(outputKey, outputValue);
		}

		@Override
		protected void cleanup(Context context)
				throws IOException, InterruptedException {
//			System.out.println("MAP counter = " + context.getCounter(Counters.MAP).getValue());

		}


	}




	public int run(String[] arg0) throws Exception {
		Configuration conf = super.getConf();
		Job job = Job.getInstance(conf, "AverageJob");
		job.setJarByClass(AverageJob.class);

		Path out = new Path("average1");
		out.getFileSystem(conf).delete(out, true);
		FileInputFormat.setInputPaths(job, "counties");
		FileOutputFormat.setOutputPath(job, out);


		job.setMapperClass(AverageMapper.class);
		job.setInputFormatClass(TextInputFormat.class);
		job.setOutputFormatClass(TextOutputFormat.class);
		job.setOutputKeyClass(NullWritable.class);
		job.setOutputValueClass(Text.class);


		return job.waitForCompletion(true)?0:1;

	}


	public static void main(String[] args) {
		int result = 0;
		try {
			result = ToolRunner.run(new Configuration(),  new AverageJob(), args);
		} catch (Exception e) {
			e.printStackTrace();
		}
		System.exit(result);

	}

}
