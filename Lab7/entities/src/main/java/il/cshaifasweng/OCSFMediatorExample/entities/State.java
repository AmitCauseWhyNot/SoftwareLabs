package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

// '-' means empty or pending. Result is X, O, D (draw) or F (server full).
public record State(long version, String board, char mark, char turn, char result)
        implements Serializable {}
