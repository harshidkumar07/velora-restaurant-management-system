package com.velora.backend.controller;

import com.velora.backend.dto.MenuCategoryRequest;
import com.velora.backend.dto.MenuItemRequest;
import com.velora.backend.entity.MenuCategory;
import com.velora.backend.entity.MenuItem;
import com.velora.backend.repository.MenuCategoryRepository;
import com.velora.backend.repository.MenuItemRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/menu")
public class MenuController {

    private final MenuCategoryRepository categoryRepository;
    private final MenuItemRepository itemRepository;

    public MenuController(MenuCategoryRepository categoryRepository,
                          MenuItemRepository itemRepository) {
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
    }

    // Public menu endpoints

    @GetMapping("/public/categories")
    public List<MenuCategory> getPublicCategories() {
        return categoryRepository.findByActiveTrue();
    }

    @GetMapping("/public/items")
    public List<MenuItem> getPublicMenuItems() {
        return itemRepository.findByAvailableTrueAndCategoryActiveTrue();
    }

    // Admin menu endpoints

    @GetMapping("/categories")
    public List<MenuCategory> getCategories() {
        return categoryRepository.findAll();
    }

    @GetMapping("/items")
    public List<MenuItem> getMenuItems() {
        return itemRepository.findAll();
    }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public MenuCategory createCategory(
            @Valid @RequestBody MenuCategoryRequest request) {

        MenuCategory category = new MenuCategory();
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setActive(request.isActive());

        return categoryRepository.save(category);
    }

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    public MenuItem createMenuItem(
            @Valid @RequestBody MenuItemRequest request) {

        MenuCategory category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Category not found"
                ));

        MenuItem item = new MenuItem();
        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setImageUrl(request.getImageUrl());
        item.setCategory(category);

        if (request.getAvailable() != null) {
            item.setAvailable(request.getAvailable());
        }

        return itemRepository.save(item);
    }

    @PutMapping("/items/{id}")
    public MenuItem updateMenuItem(
            @PathVariable Long id,
            @Valid @RequestBody MenuItemRequest request) {

        MenuItem item = itemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Menu item not found"
                ));

        MenuCategory category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Category not found"
                ));

        item.setName(request.getName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setImageUrl(request.getImageUrl());
        item.setCategory(category);

        if (request.getAvailable() != null) {
            item.setAvailable(request.getAvailable());
        }

        return itemRepository.save(item);
    }

    @DeleteMapping("/items/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMenuItem(@PathVariable Long id) {
        MenuItem item = itemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Menu item not found"
                ));

        itemRepository.delete(item);
    }

    @PutMapping("/categories/{id}")
    public MenuCategory updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody MenuCategoryRequest request) {

        MenuCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Category not found"
                ));

        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setActive(request.isActive());

        return categoryRepository.save(category);
    }

    @DeleteMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id) {

        MenuCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Category not found"
                ));

        if (!itemRepository.findByCategoryId(id).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Category contains menu items"
            );
        }

        categoryRepository.delete(category);
    }
}
