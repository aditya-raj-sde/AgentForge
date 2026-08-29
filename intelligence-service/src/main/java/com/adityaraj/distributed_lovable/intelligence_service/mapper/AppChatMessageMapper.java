package com.adityaraj.distributed_lovable.intelligence_service.mapper;



import com.adityaraj.distributed_lovable.intelligence_service.dto.appChat.AppChatMessageResponse;
import com.adityaraj.distributed_lovable.intelligence_service.entity.AppChatMessage;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AppChatMessageMapper {

    List<AppChatMessageResponse> fromListOfAppChatMessages(List<AppChatMessage> appChatMessageList);
}
