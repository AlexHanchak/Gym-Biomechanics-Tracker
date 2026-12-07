package com.bro.gym.biomechanics;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/biomechanics")
@RequiredArgsConstructor
public class BiomechanicsController {

    private final BiomechanicsService biomechanicsService;

    @PostMapping("/sets/{setEntryId}/metrics")
    @ResponseStatus(HttpStatus.CREATED)
    public BiomechanicsService.MetricResponse addMetric(
            @PathVariable Long setEntryId,
            @Valid @RequestBody BiomechanicsService.MetricRequest request
    ) {
        return biomechanicsService.recordMetric(setEntryId, request);
    }

    @GetMapping("/sets/{setEntryId}/metrics")
    public List<BiomechanicsService.MetricResponse> listMetrics(@PathVariable Long setEntryId) {
        return biomechanicsService.getMetricsForSet(setEntryId);
    }
}