package com.studytour.controller;

import com.studytour.dto.Result;
import com.studytour.entity.Video;
import com.studytour.entity.VideoProgress;
import com.studytour.entity.User;
import com.studytour.repository.UserRepository;
import com.studytour.repository.VideoProgressRepository;
import com.studytour.repository.VideoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
public class VideoController {

    private final VideoRepository videoRepository;
    private final VideoProgressRepository progressRepository;
    private final UserRepository userRepository;

    @GetMapping
    public Result<Page<Video>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(videoRepository.findByEnabledTrueOrderByCreatedAtDesc(PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    public Result<Video> detail(@PathVariable Long id) {
        return videoRepository.findById(id)
                .map(Result::success)
                .orElse(Result.error(404, "视频不存在"));
    }

    @GetMapping("/{id}/progress")
    public Result<VideoProgress> getProgress(@PathVariable Long id, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        User user = userRepository.findById(userId).orElseThrow();
        Video video = videoRepository.findById(id).orElseThrow();
        return progressRepository.findByVideoAndUser(video, user)
                .map(Result::success)
                .orElse(Result.success(null));
    }

    @PostMapping("/{id}/progress")
    public Result<String> updateProgress(@PathVariable Long id,
                                          @RequestBody Map<String, Integer> body,
                                          Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        User user = userRepository.findById(userId).orElseThrow();
        Video video = videoRepository.findById(id).orElse(null);
        if (video == null) return Result.error(404, "视频不存在");

        int watchedSeconds = body.getOrDefault("watchedSeconds", 0);
        VideoProgress progress = progressRepository.findByVideoAndUser(video, user)
                .orElseGet(() -> {
                    VideoProgress p = new VideoProgress();
                    p.setVideo(video);
                    p.setUser(user);
                    return p;
                });
        progress.setWatchedSeconds(watchedSeconds);
        boolean completed = video.getDuration() != null && watchedSeconds >= video.getDuration();
        progress.setCompleted(completed);
        progressRepository.save(progress);
        return Result.success("进度已更新");
    }
}
