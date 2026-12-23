package dev.helpdesk.web;

import dev.helpdesk.inbox.LabService;
import dev.helpdesk.inbox.Loader;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.*;

/** Loads the same inbox page in a chosen way, for the demo page. */
@RestController
@RequestMapping("/api/lab")
public class LabController {

    private final LabService lab;

    public LabController(LabService lab) {
        this.lab = lab;
    }

    @GetMapping("/{loader}")
    public LabService.Result run(@PathVariable Loader loader,
                                 @RequestParam(defaultValue = "0") @Min(0) int page,
                                 @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return lab.run(loader, page, size);
    }
}
