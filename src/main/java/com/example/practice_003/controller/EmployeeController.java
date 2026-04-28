package com.example.practice_003.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.practice_003.model.Employee;
import com.example.practice_003.model.EmployeeForm;
import com.example.practice_003.service.EmployeeService;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @ModelAttribute("positions")
    public List<String> positions() {
        return List.of("Trưởng phòng", "Nhân viên", "Thực tập sinh");
    }

    @GetMapping
    public String list(
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "sort", required = false) String sort,
            @RequestParam(name = "dir", defaultValue = "asc") String dir,
            Model model
    ) {
        model.addAttribute("employees", service.findAll(q, sort, dir));
        setParams(model, q, sort, dir);
        return "employees/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("employeeForm", new EmployeeForm());
        model.addAttribute("mode", "create");
        return "employees/form";
    }

    @PostMapping
    public String create(
            @ModelAttribute("employeeForm") EmployeeForm form
    ) {
        service.create(form);
        return "redirect:/employees";
    }

    @GetMapping("/{id}/edit")
    public String editForm(
            @PathVariable("id") Long id,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "sort", required = false) String sort,
            @RequestParam(name = "dir", defaultValue = "asc") String dir,
            Model model,
            RedirectAttributes ra
    ) {
        Employee employee = service.findById(id).orElse(null);

        if (employee == null) {
            ra.addFlashAttribute("toast", "Không tìm thấy nhân viên.");
            return "redirect:/employees";
        }

        model.addAttribute("employeeForm", toForm(employee));
        model.addAttribute("mode", "edit");
        setParams(model, q, sort, dir);
        return "employees/form";
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable("id") Long id,
            @ModelAttribute("employeeForm") EmployeeForm form,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "sort", required = false) String sort,
            @RequestParam(name = "dir", defaultValue = "asc") String dir,
            RedirectAttributes ra
    ) {
        if (service.findById(id).isEmpty()) {
            ra.addFlashAttribute("toast", "Không tìm thấy nhân viên.");
            return "redirect:/employees";
        }

        form.setId(id);
        service.update(form);

        addParams(ra, q, sort, dir);
        return "redirect:/employees";
    }

    @PostMapping("/{id}/delete")
    public String delete(
            @PathVariable("id") Long id,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "sort", required = false) String sort,
            @RequestParam(name = "dir", defaultValue = "asc") String dir,
            RedirectAttributes ra
    ) {
        service.deleteById(id);
        addParams(ra, q, sort, dir);
        return "redirect:/employees";
    }

    private EmployeeForm toForm(Employee e) {
        EmployeeForm f = new EmployeeForm();
        f.setId(e.getId());
        f.setFullName(e.getFullName());
        f.setPosition(e.getPosition());
        f.setSalary(e.getSalary());
        f.setHireDate(e.getHireDate());
        f.setEmail(e.getEmail());
        return f;
    }

    private void setParams(Model model, String q, String sort, String dir) {
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("sort", sort == null ? "" : sort);
        model.addAttribute("dir", dir == null ? "asc" : dir);
    }

    private void addParams(RedirectAttributes ra, String q, String sort, String dir) {
        if (StringUtils.hasText(q)) {
            ra.addAttribute("q", q);
        }

        if (StringUtils.hasText(sort)) {
            ra.addAttribute("sort", sort);
        }

        ra.addAttribute("dir", dir);
    }
}