package studyhub;

import org.junit.jupiter.api.Test;
import studyhub.config.StudyHubConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class StudyHubConfigTest {

    @Test
    void singletonReturnsSameInstance() {
        StudyHubConfig a = StudyHubConfig.getInstance();
        StudyHubConfig b = StudyHubConfig.getInstance();
        assertSame(a, b);
    }

    @Test
    void exposesCampusDefaults() {
        StudyHubConfig config = StudyHubConfig.getInstance();
        assertEquals("CS5800 University", config.getCampusName());
        assertEquals("USD", config.getCurrency());
        assertEquals(10.0, config.getBaseHourlyRate());
        assertEquals(1, config.getDefaultQuietCapacity());
        assertEquals(8, config.getDefaultGroupCapacity());
        assertEquals(6, config.getDefaultMultimediaCapacity());
    }
}
