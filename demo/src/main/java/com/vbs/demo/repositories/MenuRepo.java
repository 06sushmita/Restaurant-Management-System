package com.vbs.demo.repositories;

import com.vbs.demo.models.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface MenuRepo extends JpaRepository<Menu,Integer> {
    Menu findByName(String name);
}
