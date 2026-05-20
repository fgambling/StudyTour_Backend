package com.studytour.controller;

import com.studytour.dto.Result;
import com.studytour.entity.User;
import com.studytour.entity.Video;
import com.studytour.repository.UserRepository;
import com.studytour.repository.VideoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/videos")
@RequiredArgsConstructor
public class VideoAdminController {

    private final VideoRepository videoRepository;
    private final UserRepository userRepository;

    @GetMapping
    public Result<Page<Video>> list(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "20") int size) {
        return Result.success(videoRepository.findAll(PageRequest.of(page, size)));
    }

    @PostMapping
    public Result<Video> create(@RequestBody Video video, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        User creator = userRepository.findById(userId).orElseThrow();
        video.setCreator(creator);
        return Result.success(videoRepository.save(video));
    }

    @PutMapping("/{id}")
    public Result<Video> update(@PathVariable Long id, @RequestBody Video req) {
        Video video = videoRepository.findById(id).orElse(null);
        if (video == null) return Result.error(404, "视频不存在");
        video.setTitle(req.getTitle());
        video.setDescription(req.getDescription());
        video.setVideoUrl(req.getVideoUrl());
        video.setCoverUrl(req.getCoverUrl());
        video.setDuration(req.getDuration());
        video.setCredit(req.getCredit());
        video.setEnabled(req.getEnabled());
        return Result.success(videoRepository.save(video));
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        videoRepository.deleteById(id);
        return Result.success("删除成功");
    }
}
