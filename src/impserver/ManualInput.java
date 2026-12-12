package impserver;

import java.io.Reader;
import java.io.Writer;
import java.util.Collection;
import java.util.List;

import project.server.DataLocation;

public class ManualInput implements DataLocation{

    private List<Integer> inputs;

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
        return inputs != null;
    }

    public Collection<Integer> getInputs() {
        return inputs;
    }
    
}
