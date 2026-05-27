package com.taxibooking.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.taxibooking.common.Result;
import com.taxibooking.dto.AiFillRequest;
import com.taxibooking.dto.AiFillResponse;
import com.taxibooking.dto.BookingRequest;
import com.taxibooking.entity.BookingOrder;
import com.taxibooking.entity.VehicleType;
import com.taxibooking.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @GetMapping("/vehicle-types")
    public Result<List<VehicleType>> getVehicleTypes() {
        return Result.ok(bookingService.getVehicleTypes());
    }

    @PostMapping("/bookings")
    public Result<BookingOrder> submit(@Valid @RequestBody BookingRequest request) {
        return Result.ok(bookingService.submit(request));
    }

    @GetMapping("/bookings")
    public Result<Page<BookingOrder>> getOrders(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(bookingService.getOrders(userId, page, size));
    }

    @PostMapping("/ai/auto-fill")
    public Result<AiFillResponse> aiFill(@RequestBody AiFillRequest request) {
        return Result.ok(bookingService.aiFill(request));
    }

    @GetMapping("/user/{id}/points")
    public Result<Integer> getUserPoints(@PathVariable Long id) {
        return Result.ok(bookingService.getUserPoints(id));
    }
}
