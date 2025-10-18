package com.example.taskmenu.service;

import com.example.taskmenu.dto.request.MenuRequest;
import com.example.taskmenu.dto.response.MenuResponse;
import com.example.taskmenu.dto.request.OrderRequest;
import com.example.taskmenu.dto.response.PaymentResponse;

import java.util.List;

public interface MenuService {
    MenuResponse createMenu(MenuRequest menuRequest);

    MenuResponse getMenuById(Long id);

    List<MenuResponse> getAllMenus();


    MenuResponse updateMenu(Long id, MenuRequest menuRequest);

    void deleteMenu(Long id);
    public PaymentResponse orderFood(OrderRequest request);
}
