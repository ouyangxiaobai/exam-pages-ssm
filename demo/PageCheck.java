import com.extr.util.PagingUtil;
import java.util.*;
import java.util.regex.*;
public class PageCheck {
    static void check(int page,int total,int first,int last) {
        String html=PagingUtil.getPagelink(page,total,"","student/exam-his");
        Matcher m=Pattern.compile(">([0-9]+)</a>").matcher(html);
        List<Integer> actual=new ArrayList<>(),expected=new ArrayList<>();
        while(m.find()) actual.add(Integer.valueOf(m.group(1)));
        for(int i=first;i<=last;i++) expected.add(i);
        if(!actual.equals(expected)) throw new AssertionError(actual);
        System.out.println(page+"/"+total+" "+actual);
    }
    public static void main(String[] args) {
        check(1,1,1,0);
        check(1,20,1,10);
        check(10,20,5,14);
        check(20,20,15,20);
        check(25,20,15,20);
    }
}
