package com.example.taskmenu.mapper;

import com.example.taskmenu.dto.request.MenuRequest;
import com.example.taskmenu.dto.response.MenuResponse;
import com.example.taskmenu.entity.MenuEntity;

public class MenuMapper {

    public static MenuEntity toRequest(MenuRequest menuRequest) {
        return MenuEntity.builder().
                name(menuRequest.getName()).
                price(menuRequest.getPrice()).
                restaurantId(menuRequest.getRestaurantId()).

                build();
    }

        public static MenuResponse toResponse(MenuEntity menuEntity) {

        return MenuResponse.builder().
                name(menuEntity.getName()).
                price(menuEntity.getPrice()).
                restaurantId(menuEntity.getRestaurantId()).
                build();

    }
}
