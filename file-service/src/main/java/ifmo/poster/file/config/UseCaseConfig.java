package ifmo.poster.file.config;

import ifmo.poster.file.application.FileApplicationService;
import ifmo.poster.file.application.port.in.FileUseCase;
import ifmo.poster.file.application.port.out.BinaryStorage;
import ifmo.poster.file.application.port.out.FileEventPublisher;
import ifmo.poster.file.application.port.out.FileMetadataRepository;
import ifmo.poster.file.application.port.out.TransactionRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public FileUseCase fileUseCase(
            FileMetadataRepository repository,
            BinaryStorage storage,
            FileEventPublisher eventPublisher,
            TransactionRunner transactionRunner,
            @Value("${file-storage.max-bytes:10485760}") long maxSize
    ) {
        return new FileApplicationService(repository, storage, eventPublisher, transactionRunner, maxSize);
    }
}
