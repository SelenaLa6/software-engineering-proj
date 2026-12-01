package impserver.impcompute;
import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import project.server.computation.ComputationApi;
import project.server.computation.ComputeRequest;
import project.server.computation.ComputeResponse;
import project.server.computation.ComputeResponseCode;

public class ComputeEngineImp implements ComputationApi {
    
    public ComputeResponse compute(ComputeRequest request) {
    
        try {

            if (request == null ) {
                return new ComputeResponseImp(null, ComputeResponseCode.MISSING_PARAMETER_OR_INFO, "Missing request");
            }
            if (request.getInputData() == null) {
                return new ComputeResponseImp(null, ComputeResponseCode.MISSING_PARAMETER_OR_INFO, "Missing input data");
            }

            /*
            Block delimiters are not checked; they are optional.
            However, field and record delimiters are required and should be non-empty.
            */
            if (request.getFieldDelim() == null || request.getFieldDelim().equals("")) {
                return new ComputeResponseImp(null, ComputeResponseCode.MISSING_DELIMITER, "Missing field delimiter");
            }
            if (request.getRecordDelim() == null || request.getRecordDelim().equals("")) {
                return new ComputeResponseImp(null, ComputeResponseCode.MISSING_DELIMITER, "Missing record delimiter");
            }

            FormatBuilder fb = new FormatBuilder()
                .setFieldDelim(request.getFieldDelim())
                .setOpenBlockDelim(request.getOpenBlockDelim())
                .setCloseBlockDelim(request.getCloseBlockDelim())
                .setRecordDelim(request.getRecordDelim());

            Function<Map.Entry<Integer,Integer>,String> formatOutput = fb.build();


            Collection<Integer> input = request.getInputData();

            Collection<String> output = input.stream()
                .map(num -> mapNthDigit.apply(num))
                .map(pair -> formatOutput.apply(pair))
                .collect(Collectors.toList());

                
            return new ComputeResponseImp(
                output, 
                ComputeResponseCode.SUCCESS
            ); 

        } catch (IllegalArgumentException e) {
        
            return new ComputeResponseImp(null, ComputeResponseCode.ILLEGAL_INPUT, e.getMessage());
            
        } catch (Exception e) {

            return new ComputeResponseImp(null, ComputeResponseCode.FAILURE, e.getMessage());

        }

    }

    /*
    Map.Entry is used to keep both input & output together for formatting purposes.
    */
    private Function<Integer, Map.Entry<Integer,Integer>> mapNthDigit = (n) -> {
        if (n < 1) {
            throw new IllegalArgumentException("Argument must be a positive integer");
        }
        Integer nthDigit = getNthDigit(n);
        Map.Entry<Integer,Integer> pair = Map.entry(n, nthDigit);
        return pair;
    };

    private Integer getNthDigit(Integer n) {
        Integer currentNum = 1;
        String numStr = "" + currentNum;

        for (int i = 1; i < n; i++) {
            numStr = numStr.substring(1);
            if (numStr.isEmpty()) {
                numStr = "" + ++currentNum;
            }
        }

        return Integer.parseInt("" + numStr.charAt(0));
    }

    /*
    Builder for the format function, since delimiters will differ between jobs.
    */
    private class FormatBuilder {

        private String fieldDelim;
        private String recordDelim;
        private String openBlockDelim;
        private String closeBlockDelim;

        public FormatBuilder setFieldDelim(String c) {
            this.fieldDelim = adjustString(c);
            return this;
        }

        public FormatBuilder setRecordDelim(String c) {
            this.recordDelim = adjustString(c);
            return this;
        }

        public FormatBuilder setOpenBlockDelim(String c) {
            this.openBlockDelim = adjustString(c);
            return this;
        }

        public FormatBuilder setCloseBlockDelim(String c) {
            this.closeBlockDelim = adjustString(c);
            return this;
        }

        public Function<Map.Entry<Integer,Integer>,String> build() {

            try {
                StringBuilder sb = new StringBuilder()
                    .append(openBlockDelim)
                    .append("%d")
                    .append(fieldDelim)
                    .append("%d")
                    .append(closeBlockDelim)
                    .append(recordDelim);

                return (pair) -> {
                    String format = new String(sb);
                    return String.format(
                        format,
                        pair.getKey(),
                        pair.getValue()
                    );
                };
            } catch (Exception e) {
                throw e;
            }

        }

        private String adjustString(String c) {
            return fixPercent(emptyIfNull(c));
        }

        private String emptyIfNull(String c) {
            return c != null ? c : "";
        }

        private String fixPercent(String c) {
            return c.replaceAll("%","%%");
        }

    }

}
