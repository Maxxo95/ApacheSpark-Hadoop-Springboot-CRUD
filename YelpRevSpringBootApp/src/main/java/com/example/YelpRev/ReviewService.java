package com.example.YelpRev;



import  com.example.YelpRev.Review;

import java.io.IOException;
import java.util.List;
// interface to handle the methods for the webApp back end process 

public interface ReviewService {

	
            // get reviews By number to print
	    List<Review> getTestReviews(Integer n);
 // get review by rowNumber
	   
	    List<Review> getReviewsByRowNumber(int rowNumber) throws IOException;	 
// delete Review
	     void deleteReviewByRowNumber(int rowNumber);
// create review method
	     List<Review> createRev(Review review) throws IOException;
	     public boolean userAuthentication(String username, String password) throws IOException;
	}


