// FILE: src/main/java/com/example/posbackend/dto/user/SetActiveRequest.java
package com.example.posbackend.dto.user;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SetActiveRequest {
    private boolean active;
}
