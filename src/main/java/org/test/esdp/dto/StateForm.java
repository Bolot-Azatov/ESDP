package org.test.esdp.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Range;
import org.test.esdp.model.StateScale;

@Data
@NoArgsConstructor
public class StateForm {

    @NotNull(message = "{cabinet.state.validation.energy.required}")
    @Range(min = StateScale.MIN, max = StateScale.MAX, message = "{cabinet.state.validation.range}")
    private Integer energyLevel = StateScale.MIDDLE;

    @NotNull(message = "{cabinet.state.validation.clarity.required}")
    @Range(min = StateScale.MIN, max = StateScale.MAX, message = "{cabinet.state.validation.range}")
    private Integer mentalClarity = StateScale.MIDDLE;

    @NotNull(message = "{cabinet.state.validation.stress.required}")
    @Range(min = StateScale.MIN, max = StateScale.MAX, message = "{cabinet.state.validation.range}")
    private Integer stressLevel = StateScale.MIDDLE;

    @NotNull(message = "{cabinet.state.validation.sleep.required}")
    @Range(min = StateScale.MIN, max = StateScale.MAX, message = "{cabinet.state.validation.range}")
    private Integer sleepQuality = StateScale.MIDDLE;

    @Size(max = 1000, message = "{cabinet.state.validation.notes.size}")
    private String notes;
}
