package com.krikbuzz.live.controller;

import com.krikbuzz.live.dto.MatchDtos.SimulatorStatusDto;
import com.krikbuzz.live.dto.MatchDtos.SpeedUpdateRequest;
import com.krikbuzz.live.service.SimulatorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/simulator")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Simulator", description = "Start, pause, resume, reset, and configure simulator speed")
public class AdminSimulatorController {

    private final SimulatorService simulatorService;

    public AdminSimulatorController(SimulatorService simulatorService) {
        this.simulatorService = simulatorService;
    }

    @PostMapping("/start")
    @Operation(summary = "Start the match simulator")
    public ResponseEntity<SimulatorStatusDto> start() {
        return ResponseEntity.ok(simulatorService.start());
    }

    @PostMapping("/pause")
    @Operation(summary = "Pause the match simulator")
    public ResponseEntity<SimulatorStatusDto> pause() {
        return ResponseEntity.ok(simulatorService.pause());
    }

    @PostMapping("/resume")
    @Operation(summary = "Resume the match simulator")
    public ResponseEntity<SimulatorStatusDto> resume() {
        return ResponseEntity.ok(simulatorService.resume());
    }

    @PostMapping("/reset")
    @Operation(summary = "Archive current match and start a fresh demo match")
    public ResponseEntity<SimulatorStatusDto> reset() {
        return ResponseEntity.ok(simulatorService.reset());
    }

    @PutMapping("/speed")
    @Operation(summary = "Update delivery interval (500ms to 3000ms)")
    public ResponseEntity<SimulatorStatusDto> updateSpeed(@Valid @RequestBody SpeedUpdateRequest request) {
        return ResponseEntity.ok(simulatorService.updateSpeed(request.intervalMs()));
    }
}
