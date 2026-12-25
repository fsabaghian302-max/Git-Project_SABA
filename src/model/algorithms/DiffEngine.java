package model.algorithms;

public class DiffEngine {
    public String buildConflictContent(String oursContent, String theirsContent) {
        StringBuilder sb = new StringBuilder();
        sb.append("<<<<<<< ours\n");
        if (oursContent != null && oursContent.length() > 0) {
            sb.append(oursContent);
            if (!oursContent.endsWith("\n")) {
                sb.append("\n");
            }
        }
        sb.append("=======\n");
        if (theirsContent != null && theirsContent.length() > 0) {
            sb.append(theirsContent);
            if (!theirsContent.endsWith("\n")) {
                sb.append("\n");
            }
        }
        sb.append(">>>>>>> theirs\n");
        return sb.toString();
    }

    public boolean hasConflictMarkers(String content) {
        if (content == null) {
            return false;
        }
        String[] lines = content.split("\r?\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (line.startsWith("<<<<<<<") || line.equals("=======") || line.startsWith(">>>>>>>")) {
                return true;
            }
        }
        return false;
    }
}
