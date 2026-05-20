package com.studytour.controller;

import com.studytour.dto.Result;
import com.studytour.entity.PublicContent;
import com.studytour.repository.PublicContentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    private final PublicContentRepository publicContentRepository;

    @GetMapping("/{type}")
    public Result<PublicContent> get(@PathVariable String type) {
        return publicContentRepository.findByType(type)
                .map(Result::success)
                .orElse(Result.error(404, "内容不存在"));
    }
}
