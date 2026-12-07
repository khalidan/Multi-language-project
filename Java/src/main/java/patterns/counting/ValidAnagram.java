package patterns.counting;

public class ValidAnagram {
    public boolean isAnagram(String s, String t) {
        if (s.length() != t.length()) return false;

        int[] count = new int[26];
        int base = 'a';

        for (int i = 0; i < s.length(); i++) {
            count[s.charAt(i) - base]++;
            count[t.charAt(i) - base]--;
        }

        for (int i : count) {
            if (i != 0) return false;
        }

        return true;
    }
}
