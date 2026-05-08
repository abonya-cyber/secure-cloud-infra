package kz.narxoz.securecloud.repository;

import kz.narxoz.securecloud.model.UserAccount;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;

import java.util.Map;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepository {

    private final DynamoDbClient dynamoDbClient;

    @Value("${app.aws.dynamodb.table-name}")
    private String tableName;

    public Optional<UserAccount> findByUsername(String username) {
        var request = GetItemRequest.builder()
                .tableName(tableName)
                .key(Map.of(
                        "username", AttributeValue.builder().s(username).build()
                ))
                .build();

        var response = dynamoDbClient.getItem(request);

        if (!response.hasItem() || response.item().isEmpty()) {
            return Optional.empty();
        }

        var item = response.item();

        return Optional.of(new UserAccount(
                item.get("username").s(),
                item.get("password").s(),
                item.get("role").s()
        ));
    }

    public void save(UserAccount userAccount) {
        var request = PutItemRequest.builder()
                .tableName(tableName)
                .item(Map.of(
                        "username", AttributeValue.builder().s(userAccount.getUsername()).build(),
                        "password", AttributeValue.builder().s(userAccount.getPassword()).build(),
                        "role", AttributeValue.builder().s(userAccount.getRole()).build()
                ))
                .build();

        dynamoDbClient.putItem(request);
    }
}