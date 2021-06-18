package es.gossan.intranet.app.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

public class GenericResponseRestDTO {

    @Getter
    @Setter
    private boolean error;

    @Getter
    @Setter
    private List<String> msgs;

    public GenericResponseRestDTO() {
        this(false);
    }

    public GenericResponseRestDTO(boolean error) {
        this.error = error;
    }

    public void clear() {
        if (msgs != null)
            msgs.clear();
    }

    public void addMsg(String msg) {
        if (msg != null) {
            if (msgs == null)
                msgs = new ArrayList<>();
            msgs.add(msg);
        }
    }
}
