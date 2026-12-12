package impserver;

import java.io.Reader;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import project.server.DataLocation;

public class StringList implements DataLocation{

    private List<String> values;

    public StringList() {
        values = Collections.synchronizedList(new ArrayList<String>());
    }

    @Override
    public Reader getReader() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getReader'");
    }

    @Override
    public Writer getWriter() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getWriter'");
    }

    @Override
    public boolean exists() {
        return values != null;
    }

    public Collection<String> readValues() {
        return deepCopyInput(values);
    }

    public void writeValue(String num) {
        values.add(num);
    }

    public void writeValues(Collection<String> nums) {
        values.addAll(nums);
    }

    private List<String> deepCopyInput(List<String> originalList) {
        List<String> newList = new ArrayList<>();
        for (String item : originalList) {
            newList.add(item);
        }
        return newList;
    }

    @Override
    public String getName() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getName'");
    }
    
}
