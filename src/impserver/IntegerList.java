package impserver;

import java.io.Reader;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import project.server.DataLocation;

public class IntegerList implements DataLocation{

    private List<Integer> values;

    public IntegerList() {
        values = Collections.synchronizedList(new ArrayList<Integer>());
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

    public Collection<Integer> readValues() {
        return deepCopyInput(values);
    }

    public void writeValue(Integer num) {
        values.add(num);
    }

    public void writeValues(Collection<Integer> nums) {
        values.addAll(nums);
    }

    private List<Integer> deepCopyInput(List<Integer> originalList) {
        List<Integer> newList = new ArrayList<>();
        for (Integer item : originalList) {
            newList.add(item);
        }
        return newList;
    }
    
}
