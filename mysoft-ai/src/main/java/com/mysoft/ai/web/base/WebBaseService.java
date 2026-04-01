package com.mysoft.ai.web.base;

import com.mysoft.ai.platform.facade.PlatformServiceFacade;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;

@Getter
public abstract class WebBaseService {

    @Autowired
    protected PlatformServiceFacade platformServiceFacade;

}
