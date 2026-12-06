package ifmo.poster.event.domain;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Getter
@Setter
@NoArgsConstructor
public class EventTag {
    private Long id; 
    private Long eventId;
    private Long tagId;
    public EventTag(Long eventId, Long tagId) {
        this.eventId = eventId;
        this.tagId = tagId;
    }
}