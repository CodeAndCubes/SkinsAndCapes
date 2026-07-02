package com.codeandcubes.core.source;

import com.codeandcubes.core.resolve.GameIdentity;
import com.codeandcubes.core.resolve.UserProfile;

public interface ProfileSource {

    String name();

    int priority();

    UserProfile resolve(GameIdentity identity) throws Exception;
}
