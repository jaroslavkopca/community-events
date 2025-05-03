package cvut.fel.cz.chat.model;

import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Getter
@Setter
@Document("group_chats")
public class GroupChat extends AbstractChat {

    @Field("eventId")
    private Long eventId;

    @Field("participantIds")
    private List<Long> participantIds;
}
