package com.mysoft.ai.platform.base;

import com.mysoft.ai.platform.facade.PlatformServiceFacade;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;

@Getter
public abstract class PlatformBaseController {

    @Autowired
    protected PlatformServiceFacade platformServiceFacade;

}
