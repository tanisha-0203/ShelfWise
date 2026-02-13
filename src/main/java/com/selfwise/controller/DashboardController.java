package com.selfwise.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.selfwise.model.Book;
import com.selfwise.model.Issue;
import com.selfwise.model.Student;
import com.selfwise.service.BookService;
import com.selfwise.service.IssueService;
import com.selfwise.service.StudentService;

@Controller
public class DashboardController {

    @Autowired
    private BookService bookService;
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private IssueService issueService;

    @GetMapping("/")
    public String dashboard(Model model) {
        // Calculate statistics
        List<Book> allBooks = bookService.getAllBooks();
        List<Student> allStudents = studentService.getAllStudents();
        List<Issue> allIssues = issueService.getAllIssues();
        
       // Total copies count
        int totalCopies = allBooks.stream()
    .mapToInt(Book::getTotalCopies)
    .sum();
        
        // Available books (sum of all available copies)
        // Available books (sum of all available copies)
    int availableBooks = allBooks.stream()
    .mapToInt(Book::getAvailableCopies)
    .sum();
        
        // Total students
        int totalStudents = allStudents.size();
        
        // Active issues (books currently issued)
        long activeIssues = allIssues.stream()
                .filter(issue -> issue.getStatus() == Issue.IssueStatus.ISSUED)
                .count();
        
        // Overdue books
        long overdueBooks = allIssues.stream()
                .filter(issue -> issue.getStatus() == Issue.IssueStatus.OVERDUE)
                .count();
        
        // Add to model
        model.addAttribute("totalCopies", totalCopies);
        model.addAttribute("availableBooks", availableBooks);
        model.addAttribute("totalStudents", totalStudents);
        model.addAttribute("activeIssues", activeIssues);
        model.addAttribute("overdueBooks", overdueBooks);
        
        return "index"; // Make sure this matches your template name
    }

    @GetMapping("/dashboard")
    public String dashboardAlternate(Model model) {
        // Same logic as above, in case you access via /dashboard URL
        return dashboard(model);
    }
}