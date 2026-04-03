package okved.model;

import java.util.List;

public record RawOkvedNode(
        String code,
        String name,
        List<RawOkvedNode> items
) {
}