package com.swd.ljdw.location.service.address;


import com.swd.ljdw.location.entity.address.AddressPosition;
import org.springframework.beans.factory.InitializingBean;

/**
 * @author Mayn
 */
public interface AddressParser extends InitializingBean {

	String getAddress (AddressPosition position);
}
