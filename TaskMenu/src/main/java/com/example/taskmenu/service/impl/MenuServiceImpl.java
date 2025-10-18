package com.example.taskmenu.service.impl;

import com.esotericsoftware.minlog.Log;
import com.example.taskmenu.PaymentClient;
import com.example.taskmenu.dto.request.MenuRequest;
import com.example.taskmenu.dto.response.MenuResponse;
import com.example.taskmenu.dto.request.OrderRequest;
import com.example.taskmenu.dto.request.PaymentRequest;
import com.example.taskmenu.dto.response.PaymentResponse;
import com.example.taskmenu.entity.MenuEntity;
import com.example.taskmenu.exception.MenuNotFoundException;
import com.example.taskmenu.mapper.MenuMapper;
import com.example.taskmenu.repository.MenuRepository;
import com.example.taskmenu.service.MenuProducer;
import com.example.taskmenu.service.MenuService;
import com.example.taskmenu.util.CacheUtil;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import static lombok.AccessLevel.*;

@Service
@FieldDefaults(level = PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Slf4j
public class MenuServiceImpl implements MenuService {
    MenuRepository menuRepository;
     CacheUtil cacheUtil;
     MenuProducer menuProducer;
     PaymentClient paymentClient;

    @Override
    public MenuResponse updateMenu(Long id, MenuRequest menuRequest) {
        MenuEntity menuEntity = menuRepository.findById(id).orElseThrow(()->new MenuNotFoundException("Menu not found"));
        menuEntity.setName(menuRequest.getName());
        menuEntity.setPrice(menuRequest.getPrice());
        menuEntity.setRestaurantId(menuRequest.getRestaurantId());

        MenuEntity uptated= menuRepository.save(menuEntity);
        MenuResponse response = MenuMapper.toResponse(uptated);

        cacheUtil.saveCache(getKey(id),response,15L, ChronoUnit.MINUTES);
        log.info("♻️ Menu with id={} updated -> cache refreshed", id);
        return response;

    }

    @Override
    public List<MenuResponse> getAllMenus() {
        List<MenuResponse> cachedMenus = cacheUtil.get(getAllKey());
        if (cachedMenus != null) {
            Log.info("Redisden oxundu");
            return cachedMenus;
        }


        List<MenuResponse> menus = menuRepository.findAll()
                .stream()
                .map(MenuMapper::toResponse)
                .collect(Collectors.toList());

        cacheUtil.saveCache(getAllKey(), menus, 10L, ChronoUnit.MINUTES);
          Log.info("DB-dan oxundu");
        return menus;

    }







    @Override
    public MenuResponse getMenuById(Long id) {
        MenuResponse cachedMenu = cacheUtil.get(getKey(id));
        if (cachedMenu != null) {
            log.info("✅ Menu with id={} fetched from Redis cache", id);
            return cachedMenu;
        }
        log.info("📂 Menu with id={} fetched from Database", id);
        MenuEntity menuNotFound = menuRepository.findById(id).orElseThrow(() -> new MenuNotFoundException("Menu not found"));
        MenuResponse response = MenuMapper.toResponse(menuNotFound);

        cacheUtil.saveCache(getKey(id), response, 15L, ChronoUnit.SECONDS);
        return response;

    }

    @Override
    public MenuResponse createMenu(MenuRequest menuRequest) {
        MenuEntity save = menuRepository.save(MenuMapper.toRequest(menuRequest));
        MenuResponse response = MenuMapper.toResponse(save);
        cacheUtil.saveCache(getKey(save.getId()),response, 15L, ChronoUnit.SECONDS);
        log.info("🆕 Menu with  created -> cached and menu_all invalidated");
        menuProducer.sendMenuCreated(save.getName());
        return response;
    }

    @Override
    public void deleteMenu(Long id) {
        MenuEntity existing = menuRepository.findById(id)
                .orElseThrow(() -> new MenuNotFoundException("Menu not found with id: " + id));

        existing.setAvailable(false);

        menuRepository.save(existing);

        cacheUtil.deleteCache(getKey(id));
        log.info("🗑️ Menu with id={} deleted -> cache cleared", id);

    }

    public PaymentResponse orderFood(OrderRequest request) {
        List<MenuEntity> menus = menuRepository.findAllById(request.getMenuIds());

        double totalPrice = menus.stream()
                .mapToDouble(MenuEntity::getPrice)
                .sum();



        PaymentRequest paymentRequest = new PaymentRequest(
                request.getUserId(),
                BigDecimal.valueOf(totalPrice).doubleValue()
        );




        return paymentClient.createPayment(paymentRequest);
    }



    private String getKey(Long id){
        return "menu_id:"+id;
    }

    private String getAllKey(){
        return "menu_all:";
    }

}
