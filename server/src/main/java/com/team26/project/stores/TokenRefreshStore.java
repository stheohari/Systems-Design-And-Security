package com.team26.project.stores;


import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Component
public class TokenRefreshStore {

    private final Set<String> usersToRefresh = Collections.synchronizedSet(new HashSet<>());


    public void flagUserForRefresh(String email) {
        usersToRefresh.add(email);
    }
    public boolean isUserForRefresh(String email) {
        return usersToRefresh.contains(email);
    }

    public boolean needsRefreshAndClear(String email) {
        return usersToRefresh.remove(email);
    }


}
