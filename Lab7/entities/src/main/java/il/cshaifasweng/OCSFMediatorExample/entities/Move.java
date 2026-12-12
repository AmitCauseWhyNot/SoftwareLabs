package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

public record Move(long version, int cell) implements Serializable {}
