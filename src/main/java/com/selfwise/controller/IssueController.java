package com.selfwise.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.selfwise.model.Book;
import com.selfwise.model.Issue;
import com.selfwise.model.Issue.IssueStatus;
import com.selfwise.service.BookService;
import com.selfwise.service.IssueService;
import com.selfwise.service.StudentService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/issues")
public class IssueController {

    @Autowired
    private IssueService issueService;

    @Autowired
    private BookService bookService;

    @Autowired
    private StudentService studentService;

    // @GetMapping
    // public String listIssues(Model model, @RequestParam(value = "status", required = false) String status) {
    //     List<Issue> issues;
    //     if (status != null && status.equalsIgnoreCase("OVERDUE")) {
    //         issues = issueService.findIssuesByStatus(IssueStatus.OVERDUE);
    //     } else {
    //         issues = issueService.getAllIssues();
    //     }
    //     model.addAttribute("issues", issues);
    //     model.addAttribute("filterStatus", status);
    //     return "issues/list";
    // }
    @GetMapping
public String listIssues(Model model, @RequestParam(value = "status", required = false) String status) {
    // Debug logging
    System.out.println("=== DEBUG FILTER ===");
    System.out.println("Received status parameter: '" + status + "'");
    System.out.println("Status is null: " + (status == null));
    System.out.println("Status is empty: " + (status != null && status.isEmpty()));
    
    List<Issue> issues;
    if (status != null && !status.isEmpty() && status.equalsIgnoreCase("OVERDUE")) {
        issues = issueService.findIssuesByStatus(IssueStatus.OVERDUE);
        System.out.println("Filtering for OVERDUE issues: " + issues.size());
    } else if (status != null && !status.isEmpty() && status.equalsIgnoreCase("ISSUED")) {
        issues = issueService.findIssuesByStatus(IssueStatus.ISSUED);
        System.out.println("Filtering for ISSUED issues: " + issues.size());
    } else if (status != null && !status.isEmpty() && status.equalsIgnoreCase("RETURNED")) {
        issues = issueService.findIssuesByStatus(IssueStatus.RETURNED);
        System.out.println("Filtering for RETURNED issues: " + issues.size());
    } else {
        issues = issueService.getAllIssues();
        System.out.println("Getting all issues: " + issues.size());
    }
    
    model.addAttribute("issues", issues);
    model.addAttribute("filterStatus", status);
    return "issues/list";
}

    // @GetMapping("/issue")
    // public String showIssueForm(Model model) {
    //     model.addAttribute("issue", new Issue());
    //     model.addAttribute("books", bookService.getAvailableBooks());
    //     model.addAttribute("students", studentService.getAllStudents());
    //     return "issues/issue-add";
    // }

    @GetMapping("/issue")
public String showIssueForm(Model model) {
    model.addAttribute("issue", new Issue());
    
    // Debug logging
    System.out.println("=== DEBUGGING BOOK DROPDOWN ===");
    
    List<Book> allBooks = bookService.getAllBooks();
    List<Book> availableBooks = bookService.getAvailableBooks();
    
    System.out.println("Total books: " + allBooks.size());
    System.out.println("Available books: " + availableBooks.size());
    
    for(Book book : allBooks) {
        System.out.println("Book: " + book.getTitle() + 
                          " | Available: " + book.getAvailableCopies() + 
                          " | Total: " + book.getTotalCopies());
    }
    
    model.addAttribute("books", availableBooks);
    model.addAttribute("students", studentService.getAllStudents());
    return "issues/issue-add";
}

    @PostMapping("/issue")
    public String issueBook(@Valid @ModelAttribute("issue") Issue issue,
                            BindingResult result,
                            Model model,
                            RedirectAttributes redirectAttrs) {
        if (result.hasErrors()) {
            model.addAttribute("books", bookService.getAvailableBooks());
            model.addAttribute("students", studentService.getAllStudents());
            return "issues/issue-add";
        }
        
        if (!studentService.canIssueMoreBooks(issue.getStudent().getId())) {
            model.addAttribute("errorMessage", "Student has reached maximum allowed issued books.");
            model.addAttribute("books", bookService.getAvailableBooks());
            model.addAttribute("students", studentService.getAllStudents());
            return "issues/issue-add";
        }
       
        Book book = bookService.getBookById(issue.getBook().getId()).orElse(null);
        if (book == null || !book.isAvailable()) {
            model.addAttribute("errorMessage", "Selected book is not available for issuing.");
            model.addAttribute("books", bookService.getAvailableBooks());
            model.addAttribute("students", studentService.getAllStudents());
            return "issues/issue-add";
        }
        
        issueService.issueBook(issue);
        redirectAttrs.addFlashAttribute("successMessage", "Book issued successfully!");
        return "redirect:/issues";
    }

   @GetMapping("/return/{id}")
public String showReturnForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttrs) {
    Issue issue = issueService.getIssueById(id).orElse(null);
    if (issue == null || issue.getStatus() != IssueStatus.ISSUED) {
        redirectAttrs.addFlashAttribute("errorMessage", "Issue record not found or already returned.");
        return "redirect:/issues";
    }
    model.addAttribute("issue", issue);
    return "issues/issue-return";  // ✅ Change this to match your folder structure
}

    @PostMapping("/return/{id}")
    public String returnBook(@PathVariable("id") Long id,
                             RedirectAttributes redirectAttrs) {
        try {
            issueService.returnBook(id);
            redirectAttrs.addFlashAttribute("successMessage", "Book returned successfully!");
        } catch (RuntimeException ex) {
            redirectAttrs.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/issues";
    }
}
