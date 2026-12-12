import project.server.DataLocation;

import java.io.Reader;
import java.io.Writer;
import java.util.List;

class InMemInputConfig implements DataLocation {
     public List<Integer> inputList;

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
          // TODO Auto-generated method stub
          throw new UnsupportedOperationException("Unimplemented method 'exists'");
     }

     @Override
     public String getName() {
          // TODO Auto-generated method stub
          throw new UnsupportedOperationException("Unimplemented method 'getName'");
     }
}
