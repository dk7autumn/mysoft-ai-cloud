package com.mysoft.ai.web.base;

import com.mysoft.ai.web.facade.WebServiceFacade;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;

@Getter
public abstract class WebBaseController {

    @Autowired
    protected WebServiceFacade webServiceFacade;

}
