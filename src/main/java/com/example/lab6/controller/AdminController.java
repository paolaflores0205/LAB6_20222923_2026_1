package com.example.lab6.controller;

import com.example.lab6.entity.Cancion;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @GetMapping("/canciones")
    public String canciones(Model model) {
        List<Cancion> listaCanciones = ;

        model.addAttribute("listaMesa", listaMesa);

        return "mesas/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model, @ModelAttribute("cancion") Cancion cancion) {
//        model.addAttribute("listaDepartaments", departmentRepository.findAll());
//        model.addAttribute("listaManagers", employeeRepository.findAll());
//        model.addAttribute("listaJobs", jobRepository.findAll());
        return "admin/editFrm";
    }

    @PostMapping("/guardarNuevo")
    public String guardar(RedirectAttributes attr, Model model ) {


        HttpSession httpSession=request.getSession();

        httpSession.setAttribute("cancion");







        if (cancion.get() == 0) {
            attr.addFlashAttribute("msg", "Mesa creado exitosamente");
        } else {
            attr.addFlashAttribute("msg", "Mesa actualizado exitosamente");
        }
//            employee.setHireDate(new Date()); //le agrego esto porque el hire_date era necesario (not null)
        mesaRepository.save(mesa);
        return "redirect:/mesas/lista";


    }


}
