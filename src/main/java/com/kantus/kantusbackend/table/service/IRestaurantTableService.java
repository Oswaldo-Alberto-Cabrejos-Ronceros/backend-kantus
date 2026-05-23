package com.kantus.kantusbackend.table.service;

import com.kantus.kantusbackend.table.dto.RestaurantTableRequest;
import com.kantus.kantusbackend.table.dto.RestaurantTableResponse;
import com.kantus.kantusbackend.table.entity.RestaurantTable;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IRestaurantTableService {
    RestaurantTableResponse getTableById(Integer id);
    RestaurantTable getTableEntityById(Integer id);
    List<RestaurantTableResponse> getAllTables();
    Page<RestaurantTableResponse> searchTables(String name, Boolean status, int page, int size);
    RestaurantTableResponse createTable(RestaurantTableRequest request);
    RestaurantTableResponse updateTable(Integer id, RestaurantTableRequest request);
    void activateTable(Integer id);
    void deactivateTable(Integer id);
    void occupyTable(Integer id);
    void freeTable(Integer id);
    void deleteTable(Integer id);
}
