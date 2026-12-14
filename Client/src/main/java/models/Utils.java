package models;

public class Utils {

    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    public static String getStatusText(String status) {
        switch (status) {
            case "present": return "Присутствовал";
            case "absent": return "Отсутствовал";
            case "sick": return "Болел";
            case "parent_request": return "Заявление от родителей";
            default: return status;
        }
    }
}