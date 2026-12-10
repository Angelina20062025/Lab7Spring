package ru.kafpin.Lab7;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.kafpin.Lab7.EnrolleeDTO;
import ru.kafpin.Lab7.EnrolleeService;

@Controller
@RequestMapping("/client/enrollees")
public class EnrolleeController {

    private final EnrolleeService apiService;

    public EnrolleeController(EnrolleeService apiService) {
        this.apiService = apiService;
    }

    @GetMapping
    public String mainPage(@RequestParam(value = "searchType", required = false) String searchType,
                           @RequestParam(value = "keyword", required = false) String keyword,
                           Model model) {
        model.addAttribute("enrollees", apiService.getAllEnrollees(searchType, keyword));
        model.addAttribute("searchType", searchType);
        model.addAttribute("keyword", keyword);
        return "main";
    }

    @GetMapping("/{id}")
    public String detailsPage(@PathVariable("id") Long id, Model model) {
        EnrolleeDTO enrollee = apiService.getEnrolleeById(id);
        if (enrollee == null) {
            return "redirect:/client/enrollees";
        }
        model.addAttribute("enrollee", enrollee);
        return "details";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("enrollee", new EnrolleeDTO());
        return "edit_enrollee";
    }

    @GetMapping("/update/{id}")
    public String updateForm(@PathVariable("id") Long id, Model model) {
        EnrolleeDTO enrollee = apiService.getEnrolleeById(id);
        if (enrollee == null) {
            return "redirect:/client/enrollees";
        }
        model.addAttribute("enrollee", enrollee);
        return "edit_enrollee";
    }

    @PostMapping("/save")
    public String saveEnrollee(@ModelAttribute("enrollee") EnrolleeDTO dto) {
        if (dto.getId() == null) {
            apiService.createEnrollee(dto);
        } else {
            apiService.updateEnrollee(dto.getId(), dto);
        }
        return "redirect:/client/enrollees";
    }

    @GetMapping("/delete/{id}")
    public String deleteEnrollee(@PathVariable("id") Long id) {
        apiService.deleteEnrollee(id);
        return "redirect:/client/enrollees";
    }
}