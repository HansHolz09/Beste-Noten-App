import UIKit

enum AppSection: String, CaseIterable {
    case home
    case grades
    case timetable
    case subjectsAndTeachers = "subjects_and_teachers"
    case website
    case settings

    var title: String {
        switch self {
        case .home: String(localized: "nav_home")
        case .grades: String(localized: "nav_grades")
        case .timetable: String(localized: "nav_timetable")
        case .subjectsAndTeachers: String(localized: "nav_subjects_and_teachers")
        case .website: "beste.schule"
        case .settings: String(localized: "nav_settings")
        }
    }

    var imageName: String {
        switch self {
        case .home: "material-home"
        case .grades: "material-school"
        case .timetable: "material-date-range"
        case .subjectsAndTeachers: "material-demography"
        case .website: "material-language"
        case .settings: "material-settings"
        }
    }
}
