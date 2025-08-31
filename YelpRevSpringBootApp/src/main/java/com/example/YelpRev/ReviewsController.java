package com.example.YelpRev;
import org.springframework.stereotype.Controller;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.hadoop.conf.Configuration;

import org.apache.hadoop.hbase.Cell;
import org.apache.hadoop.hbase.CellUtil;
import org.apache.hadoop.hbase.HBaseConfiguration;
import org.apache.hadoop.hbase.TableName;
import org.apache.hadoop.hbase.client.Admin;
import org.apache.hadoop.hbase.client.Connection;
import org.apache.hadoop.hbase.client.ConnectionFactory;
import org.apache.hadoop.hbase.client.Get;
import org.apache.hadoop.hbase.client.Result;
import org.apache.hadoop.hbase.client.ResultScanner;
import org.apache.hadoop.hbase.client.Scan;
import org.apache.hadoop.hbase.client.Table;
import org.apache.hadoop.hbase.util.Bytes;
import org.apache.hbase.thirdparty.org.apache.commons.collections4.Put;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
@Controller
public class ReviewsController {
@Autowired
private ReviewService reviewService;
private ReviewsRepository reviewRep;	

public ReviewsController(ReviewsRepository reviewRep) {
    this.reviewRep = reviewRep;
}
// 
/////////////Mapping to index , recreating a fresh opening of a page
    @GetMapping("/")
    public String showLoginForm(Model model) {
        model.addAttribute("login", new Login()); // pass the user valuesd
        return "login"; //
    }

    @PostMapping("/login") // post map of the user login
    public String processLogin(Login login, Model model) throws IOException {
        
        boolean isAuthenticated = reviewService.userAuthentication(login.getUsername(), login.getPassword());// bolean if conection was successful

        if (isAuthenticated) {
            //  successful
            return "redirect:/review";// enter to the content
        } else {
            // failed
            model.addAttribute("error", "Invalid username or password");
            return "login";
        }
    }

@GetMapping("/review") // mapping of html 
public String reviewForm(Model model) {
	model.addAttribute("review", new Review()); // create review object to model data from the form 
	return "review"; // return the html 
}

@PostMapping("/review") // post after the form
public String reviewSubmit(@RequestParam("rowNumber") int rowNumber, Model model) { // take parameter from form submited
    List<Review> reviews = reviewService.getTestReviews(rowNumber); // Service review send back the info of the queries in 
    // a list of all the reviews from the array
    model.addAttribute("reviews", reviews); // pass to the Html the data of the reviewsList 
    return "return";  // return html file 
}

@GetMapping("/delete")
public String reviewForm2(Model model) {
	model.addAttribute("delete", new Review());
	return "delete";
}

@PostMapping("/delete")
public String reviewSubmit2(@RequestParam("rowNumber") int rowNumber, Model model) throws IOException {
     reviewService.deleteReviewByRowNumber(rowNumber); // here call deleteReview method passing the value of rowNumber 
     List<Review> reviews = reviewService.getReviewsByRowNumber(rowNumber); 
    model.addAttribute("reviews", reviews);
    return "return"; 
}
@GetMapping("/read")
public String reviewForm3(Model model) {
	model.addAttribute("read", new Review());
	return "read";
}

@PostMapping("/read")
public String reviewSubmit3(@RequestParam("rowNumber") int rowNumber, Model model) throws IOException {
    List<Review> reviews = reviewService.getReviewsByRowNumber(rowNumber); // Get review by rownumber Method with form input
    model.addAttribute("reviews", reviews);
    return "return"; 
}
@GetMapping("/create")
public String reviewForm4(Model model) {
	model.addAttribute("create", new Review());
	return "create";
}


@PostMapping("/create")
public String reviewSubmit4(@ModelAttribute Review review, Model model) throws IOException {
	List<Review> createRev= null;
	reviewService.createRev(review);   // calling the method to create the review with the model of a review from the form
	 List<Review> reviews = reviewService.getReviewsByRowNumber(Integer.parseInt(review.getRowNumber()));
	 model.addAttribute("reviews", reviews);
	return "return"; 
}

@GetMapping("/update")
public String reviewForm5(Model model) {
	model.addAttribute("update", new Review());
	return "update";
}


@PostMapping("/update")
public String reviewSubmit5(@ModelAttribute Review review, Model model) throws IOException {
	List<Review> createRev= null;
	reviewService.createRev(review);  
	 List<Review> reviews = reviewService.getReviewsByRowNumber(Integer.parseInt(review.getRowNumber()));
	 model.addAttribute("reviews", reviews);
	return "return"; 
}




}




