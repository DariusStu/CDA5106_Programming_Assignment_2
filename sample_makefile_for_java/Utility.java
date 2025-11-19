import java.lang.Math;

// This is a public utility class that has static helper methods
public class Utility
{
    static int computeTheCounter(int incoming_bits)
    {
        return (int) Math.pow(2, incoming_bits - 1);
    }

    static int computeTheMaxCounter(int incoming_bits)
    {
        return (int) Math.pow(2, incoming_bits) - 1;
    }

    static double formatMispredictionRate(int raw_misprediction_number, int raw_prediction_number)
    {
        return raw_misprediction_number / (double) raw_prediction_number * 100;
    }
}