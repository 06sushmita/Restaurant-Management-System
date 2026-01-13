package com.vbs.demo.controller;

import com.vbs.demo.dto.EditItemDto;
import com.vbs.demo.models.Menu;
import com.vbs.demo.repositories.MenuRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;


@RestController
@CrossOrigin(origins = "*")


public class MenuController {

    @Autowired
    private MenuRepo menuRepo;

    @GetMapping("/api/admin/menu")
    public List<Menu> getMenu() {
        return menuRepo.findAll();
    }

    @PostMapping("/api/admin/menu")
    public Menu addMenu(@RequestBody Menu menu) {
        return menuRepo.save(menu);
    }

    @PutMapping("/api/admin/menu/{id}")
    public Menu updateMenu(@RequestBody EditItemDto o, @PathVariable int id) {

        Menu menu = menuRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found"));

        menu.setName(o.getName());
        menu.setCategory(o.getCategory());
        menu.setPrice(o.getPrice());

        return menuRepo.save(menu);
    }


    @DeleteMapping("/api/admin/menu/{id}")
    public void deleteItem(@PathVariable int id){
    menuRepo.deleteById(id);
    }
}



