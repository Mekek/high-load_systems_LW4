package ifmo.poster.event.domain;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class EventTag {
    private Long id; 

    @NotNull 
    private Long eventId;

    @NotNull    
    private Long tagId;

    public EventTag(Long eventId, Long tagId) {
        this.eventId = eventId;
        this.tagId = tagId;
    }
}