package com.millionaire.mapper;
import com.millionaire.dao.entity.GameSession;
import com.millionaire.dao.entity.Player;
import com.millionaire.dao.entity.Question;
import com.millionaire.dto.GameResponse;
import com.millionaire.dto.PlayerDTO;
import com.millionaire.dto.QuestionDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
@Mapper(componentModel = "spring") // Spring bean kimi istifadə etmək üçün
public interface GameMapper {

    // Question -> QuestionDTO
    // Düzgün cavab avtomatik kənarda qalır (DTO-da olmadığı üçün)
    QuestionDTO toQuestionDto(Question question);

    // Player -> PlayerDTO
    PlayerDTO toPlayerDto(Player player);

    // GameSession + Question -> GameResponse
    // Birdən çox obyekti bir DTO-ya yığmaq üçün Mapping istifadə edirik
    @Mapping(target = "sessionId", source = "session.id")
    @Mapping(target = "currentLevel", source = "session.currentLevel")
    @Mapping(target = "isGameOver", source = "session.isGameOver")
    @Mapping(target = "message", source = "message")
    @Mapping(target = "question", source = "question")
    GameResponse toGameResponse(GameSession session, Question question, String message);
}