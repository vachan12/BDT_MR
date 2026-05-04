package hdfs;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;

public class InputStockClass {
    public static void main(String[] args) {
        try {
            // 1. Load Hadoop configuration
            Configuration conf = new Configuration();
            Path dir=new Path("STOCKS");
            FileSystem fs = FileSystem.get(conf);

            System.out.println("Created file in Stocks");

            String filename="stocks.csv";
            Path localsrc=new Path("STOCKS/"+filename);
            Path dest=new Path("STOCKS/"+filename);
            fs.copyFromLocalFile(localsrc,dest);
            String defaultfs=conf.get("fs.defaultFS");


            System.out.println("The Configuration is : "+conf);
            System.out.println("DEfault Value : "+defaultfs);

            fs.close();

        } catch (Exception e) {
            System.err.println("Error during upload: " + e.getMessage());
            e.printStackTrace();
        }
    }
}