package com.example.YelpRev;

import org.springframework.beans.factory.annotation.Autowired;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.hbase.*;
import org.apache.hadoop.hbase.client.*;
import org.apache.hadoop.hbase.util.Bytes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.logging.Logger;
import javax.annotation.PostConstruct;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
//The actually code of the methods from the interface Implemented
@Service
public  class ReviewServiceImpl implements ReviewService {
	@Autowired
	private ReviewsRepository reviewRep; // autowired for the repository like import
	

	@Override           
public List<Review> getTestReviews(Integer n) { //  check if table exist -> call getScanner for getting the reviews request 
	    List<Review> reviews = new ArrayList<>();
	    try {
	        if (!reviewRep.tableExists()) {
	            return null;
	        }

	        ResultScanner scanner = reviewRep.getScanner(n);

	        for (Result result : scanner) { // iterate over the scanner ressultant of the repository method 
	            Review review = resultToReview(result); // implements method convert from bytes to String to then create a review
	            reviews.add(review); // add to the reviews list 
	        }
	    } catch (IOException e) {
	        e.printStackTrace();
	        // Consider handling the exception more gracefully, like logging or throwing a custom exception
	    }
	    
	    return reviews;
	}


	 
public List<Review> getReviewsByRowNumber(int rowNumber) throws IOException {
    Connection connection = reviewRep.getConnection();  
    
    List<Review> reviews = new ArrayList<>();
    try {        
        TableName tableName = TableName.valueOf("YelpPhilly");
        Table table = connection.getTable(tableName);      // conect to table we could simplify here
        String rowKey = "" + rowNumber; // convert to string to match hbase variable
        Get get = new Get(Bytes.toBytes(rowKey)); // change to bytes with correct input to get
        Result result = table.get(get); // 

        if (!result.isEmpty()) { // if result is not empty add to review list resultant, (possible modification in future to get 
        	// sets of data , from row to row 
            Review review = resultToReview(result);
            reviews.add(review);
        }        
        table.close();
    } catch (IOException e) {
        e.printStackTrace();        
    }
    return reviews;
}
    @Override
    public void deleteReviewByRowNumber(int rowNumber) { // Same logic of byte converting and delet variable 
	Connection connection = reviewRep.getConnection();
	
	  try (Table table = connection.getTable(TableName.valueOf("YelpPhilly"))) {
        String rowKey = "" + rowNumber;
        Delete delete = new Delete(Bytes.toBytes(rowKey));      
        table.delete(delete);      
    } catch (IOException e) {
        e.printStackTrace();        
    }
}
public  List<Review> createRev(Review review) throws IOException{ //Same logic but instead converting string to bytes to store in hbase
	
	Connection connection = reviewRep.getConnection();
	  TableName tableName = TableName.valueOf("YelpPhilly");
     Table table = connection.getTable(tableName);
     table.put(reviewToPut(review)); // here instead of writting to print in html, writting to hbase 
    return null;
	
}



    private Put reviewToPut(Review review) {  // Method to write to Hbase when updating or creating review
        Put put = new Put(Bytes.toBytes(review.getRowNumber()));

        
        put.addColumn(Bytes.toBytes("cf"), Bytes.toBytes("business_id"), Bytes.toBytes(review.getBusinessId()));
        put.addColumn(Bytes.toBytes("cf"), Bytes.toBytes("businessName"), Bytes.toBytes(review.getBusinessName()));
        put.addColumn(Bytes.toBytes("cf"), Bytes.toBytes("cool"), Bytes.toBytes(review.getCool()));
        put.addColumn(Bytes.toBytes("cf"), Bytes.toBytes("date"), Bytes.toBytes(review.getDate()));
        put.addColumn(Bytes.toBytes("cf"), Bytes.toBytes("funny"), Bytes.toBytes(review.getFunny()));
        put.addColumn(Bytes.toBytes("cf"), Bytes.toBytes("reviewId"), Bytes.toBytes(review.getReviewId()));
        put.addColumn(Bytes.toBytes("cf"), Bytes.toBytes("stars"), Bytes.toBytes(review.getStars()));
        put.addColumn(Bytes.toBytes("cf"), Bytes.toBytes("text"), Bytes.toBytes(review.getText()));
        put.addColumn(Bytes.toBytes("cf"), Bytes.toBytes("useful"), Bytes.toBytes(review.getUseful()));
        put.addColumn(Bytes.toBytes("cf"), Bytes.toBytes("userId"), Bytes.toBytes(review.getUserId()));

        return put;
    }
    
private Review resultToReview(Result result) {  //Method to Write reviews objects to then use them in the html web 
    Review review = new Review();
    review.setRowNumber(Bytes.toString(result.getRow())); 
    for (Cell cell : result.rawCells()) {
        String qualifier = Bytes.toString(CellUtil.cloneQualifier(cell));
        String value = Bytes.toString(CellUtil.cloneValue(cell));
        switch (qualifier) {
            case "business_id":
                review.setBusinessId(value);
                break;
            case "businessname":
                review.setBusinessName(value);
                break;
            case "cool":
                review.setCool((value));
                break;
            case "date":
                review.setDate(value);
                break;
            case "funny":
                review.setFunny((value));
                break;
            case "review_id":
                review.setReviewId(value);
                break;
            case "stars":
                review.setStars((value));
                break;
            case "text":
                review.setText(value);
                break;
            case "useful":
                review.setUseful((value));
                break;
            case "user_id":
                review.setUserId(value);
                break;
            default:
             
                break;
        }
    }
    return review;
}
//this could bne in a different userRepository and services but it didnt work so I implement it
//for now like this for firsts springs of the project 
public boolean userAuthentication(String username, String password) throws IOException {
    Connection connection = null;
    Logger logger = Logger.getLogger("UserAuthentication");// method logger tool

    try {
        connection = reviewRep.getConnection(); // similar that with review get connection
        TableName tableName = TableName.valueOf("users");// get the table by name 
        Table table = connection.getTable(tableName);

        Get get = new Get(Bytes.toBytes(username)); // the identifier of the table is username so loock for it 
        Result result = table.get(get);

        if (!result.isEmpty()) {// if the resulkt is not empty check with the DB
            // Get the stored password from the result
            byte[] storedPasswordBytes = result.getValue(Bytes.toBytes("cf"), Bytes.toBytes("password"));// pass to bytes to intercat with hbase
            if (storedPasswordBytes != null) {// if not there is a password 
                String storedPassword = Bytes.toString(storedPasswordBytes);
                logger.info("Stored password: " + storedPassword);
                // Compare the stored password with the provided password
                if (storedPassword.equals(password)) {
                    return true; // Authentication successful
                } else {
                    logger.warning("Password mismatch: provided=" + password + ", stored=" + storedPassword);
                }
            } else {
                logger.warning("Stored password is null for username: " + username);
            }
        } else {
            logger.warning("No result found for username: " + username);
        }
    } catch (IOException e) {
        logger.severe("IOException occurred: " + e.getMessage());
        e.printStackTrace();
    } finally {
        if (connection != null) {
            try {
                connection.close();
            } catch (IOException e) {
                logger.severe("IOException occurred while closing connection: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    return false; // Authentication failed
}

}
