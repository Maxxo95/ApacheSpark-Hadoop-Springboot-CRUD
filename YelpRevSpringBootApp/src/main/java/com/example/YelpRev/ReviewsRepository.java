package com.example.YelpRev;


	import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.hbase.HBaseConfiguration;
import org.apache.hadoop.hbase.TableName;
	import org.apache.hadoop.hbase.client.*;
import org.springframework.stereotype.Repository;

import java.io.IOException;
	@Repository
	 //Here is the repository methods to set the connectiong needed from the db 
	
	public class ReviewsRepository {
	

	    private Connection connection;
// Constructor 
	    public ReviewsRepository() throws IOException {
	        Configuration config = HBaseConfiguration.create();
	        config.set("hbase.rootdir", "hdfs://127.0.0.1:2181/hbase");
	        this.connection = ConnectionFactory.createConnection(config);
	    }
// boolean to check if the table exist
	    public boolean tableExists() throws IOException {
	        Admin admin = connection.getAdmin();
	        boolean tableExists = admin.tableExists(TableName.valueOf("YelpPhilly"));
	        admin.close();
	        return tableExists;
	    }
  // For the get Reviews N certain N rows 
	    public ResultScanner getScanner(int limit) throws IOException {
	        Table table = connection.getTable(TableName.valueOf("YelpPhilly"));
	        Scan scan = new Scan();
	        scan.setLimit(limit); //Set the limit of rows to show 
	        table.close();
	        return table.getScanner(scan);
	       
	    }
	    // Get the table YelpPhilly and conenct
	    public Table getTable() throws IOException {
	        if (!connection.isClosed()) { // Check if connection is open
	            return connection.getTable(TableName.valueOf("YelpPhilly"));
	        } else {
	            throw new IOException("Connection is closed.");
	        }
	    }
	    public void closeConnection() throws IOException {
	        if (connection != null) {
	            connection.close();
	        }
	    } 
	    public Connection getConnection() {
	        return this.connection; // this just get the connection  
	    }

	   
	}

