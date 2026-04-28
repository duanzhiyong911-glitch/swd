package com.swd.ljdw.multimedia.service;

import com.swd.ljdw.multimedia.entity.dto.Multimedia;
import com.swd.ljdw.multimedia.entity.dto.Voice;

/**
 * @author admin
 */
public interface MultimediaService {

	void insert(Voice voice);

    /**
     * 保存
     * @param multimedia
     */
	void gatewayMultimediaInsert(Multimedia multimedia);
}
