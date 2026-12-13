package com.springboot.scm.employeeController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import com.springboot.scm.entities.*;
import com.springboot.scm.enums.*;
import com.springboot.scm.services.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/finance")
@RequiredArgsConstructor
public class FinanceController {

	@Autowired
    private  FinanceTransactionService transactionService;
	
	@Autowired
    private  FinanceCategoryService categoryService;
	
	@Autowired
    private  FinanceInvoiceService invoiceService;
	
	@Autowired
    private  FinancePaymentService paymentService;
	
	@Autowired
    private  FinanceVendorService vendorService;
	
	@Autowired
    private  FinanceBudgetService budgetService;
	
	@Autowired
    private  FinanceDashboardService dashboardService;
	
	@Autowired
	private  FinanceReportService financeReportService;
	
	@Autowired
	private  FinanceBudgetUtilizationService budgetUtilizationService;

    // ================= DASHBOARD =================

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        LocalDate today = LocalDate.now();
        LocalDate start = today.withDayOfMonth(1);
        LocalDate end = today.withDayOfMonth(today.lengthOfMonth());

        BigDecimal revenue = dashboardService.getRevenue(start, end);
        BigDecimal expenses = dashboardService.getExpenses(start, end);

        model.addAttribute("totalRevenue", revenue);
        model.addAttribute("totalExpenses", expenses);
        model.addAttribute("netProfit", revenue.subtract(expenses));
        model.addAttribute("pendingPayments",
                dashboardService.getPendingPayments(start, end));

        
        model.addAttribute("recentTransactions",
                dashboardService.getRecentTransactions());

        model.addAttribute("monthlyIncome",
                dashboardService.getMonthlyIncome());

        model.addAttribute("monthlyExpenses",
                dashboardService.getMonthlyExpenses());

        model.addAttribute("budgetUtilization",budgetUtilizationService.getDepartmentWiseBudgetUtilization());
        
        return "finance/dashboard";
    }

    // ================= TRANSACTIONS =================

    @GetMapping("/transactions")
    public String transactions(Model model) {
        model.addAttribute("transactions",
                transactionService.findAll());
        return "finance/transactions/list";
    }

    @GetMapping("/transactions/add")
    public String addTransaction(Model model) {
        model.addAttribute("transaction", new FinanceTransaction());
        loadTransactionOptions(model);
        return "finance/transactions/form";
    }

    @PostMapping("/transactions/save")
    public String saveTransaction(
            @Valid @ModelAttribute("transaction")
            FinanceTransaction transaction,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            loadTransactionOptions(model);
            return "finance/transactions/form";
        }

        transactionService.save(transaction);
        return "redirect:/finance/transactions";
    }

    @GetMapping("/transactions/edit/{id}")
    public String editTransaction(
            @PathVariable Long id, Model model) {

        model.addAttribute("transaction",
                transactionService.findById(id)
                        .orElseThrow(() ->
                            new IllegalArgumentException("Transaction not found")));

        loadTransactionOptions(model);
        return "finance/transactions/form";
    }

    @PostMapping("/transactions/delete/{id}")
    public String deleteTransaction(@PathVariable Long id) {
        transactionService.deleteById(id);
        return "redirect:/finance/transactions";
    }

    private void loadTransactionOptions(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("transactionTypes", TransactionType.values());
        model.addAttribute("paymentMethods", PaymentMethod.values());
        model.addAttribute("transactionStatuses", TransactionStatus.values());
    }

    // ================= CATEGORIES =================

    @GetMapping("/categories")
    public String categories(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "finance/categories/list";
    }

    @GetMapping("/categories/add")
    public String addCategory(Model model) {
        model.addAttribute("category", new FinanceCategory());
        model.addAttribute("categoryTypes", FinanceCategoryType.values());
        return "finance/categories/form";
    }

    @PostMapping("/categories/save")
    public String saveCategory(
            @Valid @ModelAttribute("category") FinanceCategory category,
            BindingResult result, Model model) {

        if (result.hasErrors()) {
            model.addAttribute("categoryTypes",
                    FinanceCategoryType.values());
            return "finance/categories/form";
        }

        categoryService.save(category);
        return "redirect:/finance/categories";
    }

    @GetMapping("/categories/edit/{id}")
    public String editCategory(
            @PathVariable Long id, Model model) {

        model.addAttribute("category", categoryService.findById(id));
        model.addAttribute("categoryTypes", FinanceCategoryType.values());

        return "finance/categories/form";
    }

    @PostMapping("/categories/delete/{id}")
    public String deleteCategory(@PathVariable Long id) {
        categoryService.deleteById(id);
        return "redirect:/finance/categories";
    }

    // ================= INVOICES =================

    @GetMapping("/invoices")
    public String invoices(Model model) {
        model.addAttribute("invoices", invoiceService.findAll());
        return "finance/invoices/list";
    }

    @GetMapping("/invoices/add")
    public String addInvoice(Model model) {
        model.addAttribute("invoice", new FinanceInvoice());
        model.addAttribute("invoiceStatuses", InvoiceStatus.values());
        return "finance/invoices/form";
    }

    @PostMapping("/invoices/save")
    public String saveInvoice(
            @Valid @ModelAttribute("invoice") FinanceInvoice invoice,
            BindingResult result, Model model) {

        if (result.hasErrors()) {
            model.addAttribute("invoiceStatuses",
                    InvoiceStatus.values());
            return "finance/invoices/form";
        }

        invoiceService.save(invoice);
        return "redirect:/finance/invoices";
    }

    @GetMapping("/invoices/edit/{id}")
    public String editInvoice(
            @PathVariable Long id, Model model) {

        model.addAttribute("invoice", invoiceService.findById(id));
        model.addAttribute("invoiceStatuses", InvoiceStatus.values());

        return "finance/invoices/form";
    }

    @PostMapping("/invoices/delete/{id}")
    public String deleteInvoice(@PathVariable Long id) {
        invoiceService.deleteById(id);
        return "redirect:/finance/invoices";
    }

    // ================= VENDORS =================

    @GetMapping("/vendors")
    public String vendors(Model model) {
        model.addAttribute("vendors", vendorService.findAll());
        return "finance/vendors/list";
    }

    @GetMapping("/vendors/add")
    public String addVendor(Model model) {
        model.addAttribute("vendor", new FinanceVendor());
        return "finance/vendors/form";
    }

    @PostMapping("/vendors/save")
    public String saveVendor(
            @Valid @ModelAttribute("vendor") FinanceVendor vendor,
            BindingResult result) {

        if (result.hasErrors()) {
            return "finance/vendors/form";
        }

        vendorService.save(vendor);
        return "redirect:/finance/vendors";
    }

    @GetMapping("/vendors/edit/{id}")
    public String editVendor(
            @PathVariable Long id, Model model) {

        model.addAttribute("vendor", vendorService.findById(id));
        return "finance/vendors/form";
    }

    @PostMapping("/vendors/delete/{id}")
    public String deleteVendor(@PathVariable Long id) {
        vendorService.deleteById(id);
        return "redirect:/finance/vendors";
    }

    // ================= PAYMENTS =================

    @GetMapping("/payments")
    public String payments(Model model) {
        model.addAttribute("payments", paymentService.findAll());
        model.addAttribute("paymentMethods", PaymentMethod.values());
        // Payment statuses
        model.addAttribute("paymentStatuses", TransactionStatus.values());
        model.addAttribute("transactionStatuses",
                TransactionStatus.values());
        
        return "finance/payments/list";
    }

    @GetMapping("/payments/add")
    public String addPayment(Model model) {

        FinancePayment payment = new FinancePayment();

        payment.setPaymentDate(LocalDate.now());

        model.addAttribute("payment", payment);

        // Customer invoices
        model.addAttribute("invoices", invoiceService.findAll());

        // Vendors
        model.addAttribute("vendors", vendorService.findAll());

        // Payment methods
        model.addAttribute("paymentMethods", PaymentMethod.values());

        // Payment statuses
        model.addAttribute("paymentStatuses", TransactionStatus.values());

        // Payment types
        model.addAttribute("paymentTypes", PaymentType.values());

        return "finance/payments/form";
    }

    @PostMapping("/payments/save")
    public String savePayment(
            @Valid @ModelAttribute("payment") FinancePayment payment,
            BindingResult result, Model model) {

        if (result.hasErrors()) {
            model.addAttribute("invoices", invoiceService.findAll());
            model.addAttribute("vendors", vendorService.findAll());
            model.addAttribute("paymentMethods", PaymentMethod.values());
            model.addAttribute("paymentStatuses", TransactionStatus.values());
            return "finance/payments/form";
        }

        paymentService.save(payment);
        return "redirect:/finance/payments";
    }

    @GetMapping("/payments/edit/{id}")
    public String editPayment(
            @PathVariable Long id, Model model) {

        model.addAttribute("payment", paymentService.findById(id));
        model.addAttribute("invoices", invoiceService.findAll());
        model.addAttribute("vendors", vendorService.findAll());
        model.addAttribute("paymentMethods", PaymentMethod.values());
        // Payment statuses
        model.addAttribute("paymentStatuses", TransactionStatus.values());
        model.addAttribute("transactionStatuses",
                TransactionStatus.values());

        return "finance/payments/form";
    }

    // ================= BUDGETS =================

    @GetMapping("/budgets")
    public String budgets(Model model) {
        model.addAttribute("budgets", budgetService.findAll());
        return "finance/budgets/list";
    }

    @GetMapping("/budgets/add")
    public String addBudget(Model model) {
        model.addAttribute("budget", new FinanceBudget());
        model.addAttribute("categories", categoryService.findAll());
        return "finance/budgets/form";
    }

    @PostMapping("/budgets/save")
    public String saveBudget(
            @Valid @ModelAttribute("budget") FinanceBudget budget,
            BindingResult result, Model model) {

        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            return "finance/budgets/form";
        }

        budgetService.save(budget);
        return "redirect:/finance/budgets";
    }

    @GetMapping("/budgets/edit/{id}")
    public String editBudget(
            @PathVariable Long id, Model model) {

        model.addAttribute("budget", budgetService.findById(id));
        model.addAttribute("categories", categoryService.findAll());

        return "finance/budgets/form";
    }

    @PostMapping("/budgets/delete/{id}")
    public String deleteBudget(@PathVariable Long id) {
        budgetService.deleteById(id);
        return "redirect:/finance/budgets";
    }


    // ==========================================
    // FINANCE REPORT PAGE
    // URL: /finance/reports
    // ==========================================

    @GetMapping("/reports")
    public String reports(Model model) {

        // Get calculated finance report.
        Map<String, Object> report =
                financeReportService.getFinanceReport();

        // Add summary and chart data.
        model.addAllAttributes(report);

        // Get transaction records.
        model.addAttribute(
                "transactions",
                financeReportService.getAllReportTransactions()
        );

        return "finance/reports/index";
    }

}

