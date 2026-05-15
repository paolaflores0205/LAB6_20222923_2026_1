package com.example.lab6.controller;

import com.example.lab6.entity.Cancion;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.http.HttpResponse;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @GetMapping("/dashboard")
    public String dashboard(){
        return "admin/dashboard";
    }

//    @GetMapping("/canciones")
//    public String canciones(Model model, HttpRequest request, HttpSession session) {
//
//
//        model.addAttribute("listaMesa", listaMesa);
//
//        return "mesas/lista";
//    }

    @GetMapping("/nuevo")
    public String nuevo(Model model, @ModelAttribute("cancion") Cancion cancion) {
//        model.addAttribute("listaDepartaments", departmentRepository.findAll());
//        model.addAttribute("listaManagers", employeeRepository.findAll());
//        model.addAttribute("listaJobs", jobRepository.findAll());
        return "admin/editFrm";
    }




}
