package com.example.smssender.controller;

import com.example.smssender.exception.SmsCacheException;
import com.example.smssender.service.SmsBlockService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/blocklist")
public class BlockListController {
    private final SmsBlockService blockService;

    public BlockListController(SmsBlockService blockService) {
        this.blockService = blockService;
    }

    @PostMapping("/save")
    public String blockNumber(@RequestParam String key) {
        if (key == null || key.isEmpty()) {
            throw new SmsCacheException("Phone number cannot be empty.");
        }
        blockService.blockNumber(key);
        return "Successfully Blocked Number: " + key;
    }

    @GetMapping("/get")
    public boolean isNumberBlocked(@RequestParam String key) {
        return blockService.isNumberBlocked(key);
    }
}