package pl.vistula.crud.customer;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CustomerWebController {

    private final CustomerService customerService;
    private final String studentId;

    public CustomerWebController(
            CustomerService customerService,
            @Value("${app.student-id}") String studentId) {
        this.customerService = customerService;
        this.studentId = studentId;
    }

    @GetMapping({"/", "/customers"})
    public String listCustomers(
            @RequestParam(name = "name", required = false) String name,
            Model model) {
        model.addAttribute("studentId", studentId);
        model.addAttribute("customers", customerService.findAll(name));
        model.addAttribute("nameFilter", name == null ? "" : name);
        if (!model.containsAttribute("customerForm")) {
            model.addAttribute("customerForm", new CustomerRequest());
        }
        return "customers/list";
    }

    @PostMapping("/customers")
    public String createCustomer(
            @Valid @ModelAttribute("customerForm") CustomerRequest form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("studentId", studentId);
            model.addAttribute("customers", customerService.findAll(null));
            model.addAttribute("nameFilter", "");
            return "customers/list";
        }

        try {
            customerService.create(form);
            redirectAttributes.addFlashAttribute("successMessage", "Customer added.");
        } catch (DuplicateEmailException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/customers";
    }

    @GetMapping("/customers/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Customer customer = customerService.findById(id);
            model.addAttribute("studentId", studentId);
            model.addAttribute("customerId", id);
            model.addAttribute(
                    "customerForm",
                    new CustomerRequest(customer.getFirstName(), customer.getLastName(), customer.getEmail())
            );
            return "customers/edit";
        } catch (CustomerNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/customers";
        }
    }

    @PostMapping("/customers/{id}/edit")
    public String updateCustomer(
            @PathVariable Long id,
            @Valid @ModelAttribute("customerForm") CustomerRequest form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("studentId", studentId);
            model.addAttribute("customerId", id);
            return "customers/edit";
        }

        try {
            customerService.update(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Customer updated.");
        } catch (CustomerNotFoundException | DuplicateEmailException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/customers";
    }

    @PostMapping("/customers/{id}/delete")
    public String deleteCustomer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            customerService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Customer deleted.");
        } catch (CustomerNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/customers";
    }
}
