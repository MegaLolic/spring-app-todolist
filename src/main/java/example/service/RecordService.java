package example.service;

import example.repository.RecordRepository;
import example.entity.Record;
import example.entity.RecordStatus;
import example.entity.dto.RecordContainerDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RecordService {
    private final RecordRepository recordRepository;

    @Autowired
    public RecordService(RecordRepository recordRepository) {
        this.recordRepository = recordRepository;
    }

    @Transactional(readOnly = true)
    public RecordContainerDto findAllRecords(String filterMode) {
        List<Record> records= recordRepository.findAll(Sort.by(Sort.Direction.ASC,"id"));
        int numberOfDoneRecords = (int) records.stream().filter(record -> record.getStatus() == RecordStatus.DONE).count();
        int numberOfActiveRecords = (int) records.stream().filter(record -> record.getStatus() == RecordStatus.ACTIVE).count();

        if(filterMode==null || filterMode.isBlank()){
            return new RecordContainerDto(records, numberOfDoneRecords, numberOfActiveRecords);
        }
        String filterModeInUpperCase = filterMode.toUpperCase();
        List<String> allowedFilterModes=
                Arrays.stream(RecordStatus.values())
                        .map(Enum::name)
                        .collect(Collectors.toList());
        if(allowedFilterModes.contains(filterModeInUpperCase)){
            List<Record> filterRecords= records.stream().filter(record->record.getStatus()==RecordStatus
                            .valueOf(filterModeInUpperCase))
                    .collect(Collectors.toList());
            return new RecordContainerDto(filterRecords, numberOfDoneRecords, numberOfActiveRecords);
        }else{
            return new RecordContainerDto(records, numberOfDoneRecords, numberOfActiveRecords);
        }
    }

    public void saveRecord(String title) {
        if(title!=null && !title.isBlank()) {
            recordRepository.save(new Record(title));
        }
    }
    public void updateRecordStatuc(int id, RecordStatus newStatus) {
        recordRepository.update(id,newStatus);
    }
    public void deleteRecord(int id) {
        recordRepository.deleteById(id);
    }
}
