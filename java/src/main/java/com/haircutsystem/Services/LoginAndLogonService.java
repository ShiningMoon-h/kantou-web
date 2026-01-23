package com.haircutsystem.Services;

import com.haircutsystem.Pojo.User;
import com.haircutsystem.Pojo.UserCheckInfo;

public interface LoginAndLogonService {
    UserCheckInfo login(User user);

    UserCheckInfo logon(User user);
}
