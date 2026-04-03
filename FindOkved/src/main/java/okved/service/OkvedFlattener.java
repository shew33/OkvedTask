package okved.service;

import okved.model.OkvedEntry;
import okved.model.RawOkvedNode;

import java.util.ArrayList;
import java.util.List;

public class OkvedFlattener {

    public List<OkvedEntry> flatten(List<RawOkvedNode> rootNodes) {
        List<OkvedEntry> result = new ArrayList<>();
        if (rootNodes == null) {
            return result;
        }

        for (RawOkvedNode node : rootNodes) {
            traverse(node, result);
        }

        return result;
    }

    private void traverse(RawOkvedNode node, List<OkvedEntry> result) {
        if (node == null) {
            return;
        }

        if (node.code() != null && node.name() != null) {
            String digitsOnly = node.code().replaceAll("\\D", "");
            if (!digitsOnly.isBlank()) {
                result.add(new OkvedEntry(node.code(), node.name(), digitsOnly));
            }
        }

        if (node.items() != null) {
            for (RawOkvedNode child : node.items()) {
                traverse(child, result);
            }
        }
    }
}