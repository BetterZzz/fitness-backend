package com.fitness.api.security;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DataScope {

    private final DataScopeType type;
    private final List<String> storeIds;

    private DataScope(DataScopeType type, List<String> storeIds) {
        this.type = type;
        this.storeIds = Collections.unmodifiableList(new ArrayList<String>(storeIds));
    }

    public static DataScope all() {
        return new DataScope(DataScopeType.ALL, Collections.<String>emptyList());
    }

    public static DataScope store(List<String> storeIds) {
        return new DataScope(DataScopeType.STORE, storeIds);
    }

    public DataScopeType getType() {
        return type;
    }

    public List<String> getStoreIds() {
        return storeIds;
    }
}
