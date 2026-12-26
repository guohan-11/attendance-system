package com.attendance.controller;

import com.attendance.entity.AttDevice;
import com.attendance.service.AttDeviceService;
import com.attendance.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/device")
@CrossOrigin
public class DeviceController {
    @Autowired
    private AttDeviceService deviceService;

    @GetMapping("/list")
    public Result list() {
        return Result.success(deviceService.list());
    }

    @PostMapping("/add")
    public Result add(@RequestBody AttDevice device) {
        return Result.success(deviceService.save(device));
    }

    @PutMapping("/update")
    public Result update(@RequestBody AttDevice device) {
        return Result.success(deviceService.updateById(device));
    }

    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Long id) {
        return Result.success(deviceService.removeById(id));
    }
}
