package org.test.esdp.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class StateForm {

    @NotNull(message = "{cabinet.state.validation.energy.required}")
    @Min(value = 1, message = "{cabinet.state.validation.range}")
    @Max(value = 10, message = "{cabinet.state.validation.range}")
    private Integer energyLevel = 5;

    @NotNull(message = "{cabinet.state.validation.clarity.required}")
    @Min(value = 1, message = "{cabinet.state.validation.range}")
    @Max(value = 10, message = "{cabinet.state.validation.range}")
    private Integer mentalClarity = 5;

    @NotNull(message = "{cabinet.state.validation.stress.required}")
    @Min(value = 1, message = "{cabinet.state.validation.range}")
    @Max(value = 10, message = "{cabinet.state.validation.range}")
    private Integer stressLevel = 5;

    @NotNull(message = "{cabinet.state.validation.sleep.required}")
    @Min(value = 1, message = "{cabinet.state.validation.range}")
    @Max(value = 10, message = "{cabinet.state.validation.range}")
    private Integer sleepQuality = 5;

    @Size(max = 1000, message = "{cabinet.state.validation.notes.size}")
    private String notes;
}